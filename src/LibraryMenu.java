
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;

// Library screen: view, search, add and remove songs.
// Songs come from SongLibrary (SinglyLinkedList<Song> + AVLTree<Song>).
//Title search uses an AVL tree and sorting uses Merge Sort.
public class LibraryMenu extends JPanel {

    private DefaultTableModel model = new DefaultTableModel(new String[]{"#", "Title", "Artist", "Genre"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private JTable table = new JTable(model);
    private JTextField searchField = Theme.field("Search by title");
    private JLabel count = Theme.label("", Theme.BODY, Theme.MUTED);
    private JLabel status = Theme.label(" ", Theme.BODY, Theme.MUTED);
    private JButton removeBtn = Theme.secondary("Remove Song");

    private SongLibrary library;
    // rowSongs.get(i) is the Song shown in table row i
    private java.util.ArrayList<Song> rowSongs = new java.util.ArrayList<>();
    private int nextId = 100000; // IDs for songs added in the app

    public LibraryMenu(SongLibrary library) {
        this.library = library;
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(28, 32, 24, 32));

        // Fill the table from the linked list in SongLibrary
        for (Object o : library.getSongs()) {
            Song song = (Song) o;
            addRow(song);
            nextId = Math.max(nextId, song.getSongID() + 1);
        }
        updateCount();

        // header row: title on the left, main action on the right
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.header("Library", count), BorderLayout.WEST);
        JButton addBtn = Theme.primary("+ Add Song");
        JPanel addWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        addWrap.setOpaque(false);
        addWrap.add(addBtn);
        top.add(addWrap, BorderLayout.EAST);

        // toolbar: search on the left, sort on the right
        JPanel toolbar = new JPanel(new BorderLayout(8, 0));
        toolbar.setOpaque(false);
        toolbar.setBorder(new EmptyBorder(12, 0, 0, 0));
        JButton searchBtn = Theme.secondary("Search");
        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);
        searchField.setPreferredSize(new Dimension(280, 38));
        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(searchBtn, BorderLayout.EAST);
        toolbar.add(searchRow, BorderLayout.WEST);

        JButton sortTitle = Theme.secondary("Sort by Title");
        JButton sortArtist = Theme.secondary("Sort by Artist");
        //enable sorting buttons
        sortTitle.setEnabled(true);
        sortArtist.setEnabled(true);
        JPanel sortRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        sortRow.setOpaque(false);
        sortRow.add(sortTitle);
        sortRow.add(sortArtist);
        toolbar.add(sortRow, BorderLayout.EAST);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(top, BorderLayout.NORTH);
        north.add(toolbar, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        styleTable();
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getViewport().setBackground(Theme.CARD);
        add(scroll, BorderLayout.CENTER);

        // footer: status message on the left, remove on the right
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(status, BorderLayout.WEST);
        removeBtn.setEnabled(false); // only enabled when a song is selected
        bottom.add(removeBtn, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        searchBtn.addActionListener(e -> search());
        searchField.addActionListener(e -> search()); // Enter key also searches
        addBtn.addActionListener(e -> addSong());
        removeBtn.addActionListener(e -> removeSong());
        sortTitle.addActionListener(e -> sortSongsByTitle());
        sortArtist.addActionListener(e -> sortSongsByArtist());
        table.getSelectionModel().addListSelectionListener(e -> removeBtn.setEnabled(table.getSelectedRow() != -1));
    }

    private void styleTable() {
        table.setFont(Theme.BODY);
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(Theme.ACCENT_LIGHT);
        table.setSelectionForeground(Theme.TEXT);
        table.setFillsViewportHeight(true);

        JTableHeader h = table.getTableHeader();
        h.setReorderingAllowed(false);
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
                l.setText(v.toString().toUpperCase());
                l.setFont(Theme.CAPTION);
                l.setForeground(Theme.MUTED);
                l.setBackground(new Color(0xFAFAF8));
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER), new EmptyBorder(10, 14, 10, 14)));
                return l;
            }
        });

        // padding plus a light line between rows
        DefaultTableCellRenderer cells = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, false, r, c);
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xF0EFEC)), new EmptyBorder(0, 14, 0, 14)));
                l.setForeground(c == 0 ? Theme.MUTED : Theme.TEXT);
                l.setFont(c == 1 ? Theme.BOLD : Theme.BODY);
                return l;
            }
        };
        for (int i = 0; i < 4; i++) table.getColumnModel().getColumn(i).setCellRenderer(cells);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
    }

    private void addRow(Song song) {
        model.addRow(new Object[]{model.getRowCount() + 1, song.getTitle(), song.getArtist(), song.getGenre()});
        rowSongs.add(song);
    }

    private void renumber() {
        for (int i = 0; i < model.getRowCount(); i++) model.setValueAt(i + 1, i, 0);
    }

    private void updateCount() {
        int n = library.size();
        count.setText(n + (n == 1 ? " song" : " songs"));
    }

	private void search() {

		String title = searchField.getText().trim();

		if (!InputCheck.isValidTitle(title)) {
			Theme.showStatus(status, "Enter a song title to search.", true);
			return;
		}

		// search for the song using the AVL tree
		Song foundSong = library.findSongByTitle(title);

		if (foundSong != null) {

			// find the song position in the table
			int row = rowSongs.indexOf(foundSong);

			if (row != -1) {
				table.setRowSelectionInterval(row, row);
				table.scrollRectToVisible(table.getCellRect(row, 0, true));
			}

			Theme.showStatus(status, "Found \"" + foundSong.getTitle() + "\" by " + foundSong.getArtist() + ".", false);

			return;
		}

		table.clearSelection();

		Theme.showStatus(status, "No song titled \"" + title + "\" in your library.", true);
    }

    private void addSong() {
        JTextField titleIn = new JTextField(20);
        JTextField artistIn = new JTextField(20);
        Object[] form = {"Title", titleIn, "Artist", artistIn};
        int choice = JOptionPane.showConfirmDialog(this, form, "Add Song", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) return;

        String t = titleIn.getText().trim();
        String a = artistIn.getText().trim();
        if (!InputCheck.isValidTitle(t) || !InputCheck.isValidTitle(a)) {
            Theme.showStatus(status, "Title and artist are both required (max " + InputCheck.MAX_TITLE + " characters).", true);
            return;
        }
        // Add to SongLibrary: linked list (O(1) at head) and AVL tree (O(log n))
        Song song = new Song(nextId++, t, a, "Unknown Album", "Unknown Genre", 0);
        library.addSong(song);
        model.insertRow(0, new Object[]{1, t, a, song.getGenre()});
        rowSongs.add(0, song);
        renumber();
        updateCount();
        Theme.showStatus(status, "Added \"" + t + "\" by " + a + ".", false);
    }

    private void removeSong() {
        int i = table.getSelectedRow();
        if (i == -1) return;
        String title = model.getValueAt(i, 1).toString();
        int ok = JOptionPane.showConfirmDialog(this, "Remove \"" + title + "\" from your library?",
                "Remove Song", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;
        // Remove from SongLibrary: linked list and AVL tree
        library.removeSong(rowSongs.get(i));
        rowSongs.remove(i);
        model.removeRow(i);
        renumber();
        updateCount();
        Theme.showStatus(status, "Removed \"" + title + "\".", false);
    }
    // sort songs by title using Merge Sort
    private void sortSongsByTitle() {
        Song[] sortedSongs = MergeSort.sortByTitle(
                rowSongs.toArray(new Song[0]));
        displaySortedSongs(sortedSongs, "title");
    }

    // sort songs by artist using Merge Sort
    private void sortSongsByArtist() {
        Song[] sortedSongs = MergeSort.sortByArtist(
                rowSongs.toArray(new Song[0]));
        displaySortedSongs(sortedSongs, "artist");
    }

    // Update the table with the sorted songs
    private void displaySortedSongs(Song[] sortedSongs, String sortType) {
        model.setRowCount(0);
        rowSongs.clear();

        for (Song song : sortedSongs) {
            addRow(song);
        }

        renumber();
        table.clearSelection();

        Theme.showStatus(status,
                "Songs sorted by " + sortType + ".", false);
    }
}
