
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.function.Consumer;

// Playlists screen: list of playlists on the left, details on the right.
// Each playlist is a Playlist object (songs in a SinglyLinkedList<Song>).
// All playlists are kept in a SinglyLinkedList<Playlist>; new ones go at the head in O(1).
public class PlaylistMenu extends JPanel {

    private SongLibrary library;
    private Consumer<Playlist> onPlay;

    // Our own list of playlists, newest first
    private SinglyLinkedList<Playlist> allPlaylists = new SinglyLinkedList<>();

    // Swing needs a ListModel to draw the JList; it mirrors allPlaylists for display
    private DefaultListModel<Playlist> playlists = new DefaultListModel<>();
    private JList<Playlist> list = new JList<>(playlists);
    private JTextField nameField = Theme.field("New playlist name");
    private JLabel status = Theme.label(" ", Theme.BODY, Theme.MUTED);
    private JLabel count = Theme.label("0 playlists", Theme.BODY, Theme.MUTED);

    private CardLayout leftCards = new CardLayout();
    private JPanel leftBody = new JPanel(leftCards);

    private JLabel detailTitle = Theme.label("No playlist selected", Theme.H2, Theme.TEXT);
    private JLabel detailInfo = Theme.label(" ", Theme.BODY, Theme.MUTED);
    private JLabel detailEmpty = Theme.label("Select a playlist on the left to see its songs.", Theme.BODY, Theme.MUTED);
    private CardLayout middleCards = new CardLayout();
    private JPanel middle = new JPanel(middleCards);
    private DefaultListModel<Song> songModel = new DefaultListModel<>();
    private JList<Song> songList = new JList<>(songModel);
    private JButton addSong = Theme.primary("+ Add Song");
    private JButton removeSong = Theme.secondary("Remove Song");
    private JButton play = Theme.primary("Play");

    public PlaylistMenu(SongLibrary library, Consumer<Playlist> onPlay) {
        this.library = library;
        this.onPlay = onPlay;

        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(28, 32, 24, 32));

        add(Theme.header("Playlists", count), BorderLayout.NORTH);

        JPanel body = new JPanel(new GridLayout(1, 2, 16, 0));
        body.setOpaque(false);
        body.add(buildLeft());
        body.add(buildRight());
        add(body, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        updateButtons();
    }

    private JPanel buildLeft() {
        JPanel left = Theme.card(new BorderLayout(0, 12));

        JPanel createRow = new JPanel(new BorderLayout(8, 0));
        createRow.setOpaque(false);
        JButton create = Theme.primary("Create");
        createRow.add(nameField, BorderLayout.CENTER);
        createRow.add(create, BorderLayout.EAST);
        left.add(createRow, BorderLayout.NORTH);

        list.setFont(Theme.BOLD);
        list.setFixedCellHeight(40);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setSelectionBackground(Theme.ACCENT_LIGHT);
        list.setSelectionForeground(Theme.TEXT);
        list.setCellRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                Playlist p = (Playlist) v;
                String text = p.getPlaylistName() + "  (" + p.size() + ")";
                JLabel c = (JLabel) super.getListCellRendererComponent(l, text, i, s, false);
                c.setBorder(new EmptyBorder(0, 12, 0, 12));
                return c;
            }
        });
        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        // empty state shown until the first playlist is created
        JPanel empty = new JPanel(new GridBagLayout());
        empty.setOpaque(false);
        JLabel emptyMsg = Theme.label("<html><div style='text-align:center'>No playlists yet.<br>Type a name above and click Create.</div></html>",
                Theme.BODY, Theme.MUTED);
        empty.add(emptyMsg);

        leftBody.setOpaque(false);
        leftBody.add(empty, "empty");
        leftBody.add(scroll, "list");
        left.add(leftBody, BorderLayout.CENTER);

        create.addActionListener(e -> createPlaylist());
        nameField.addActionListener(e -> createPlaylist());
        list.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showDetails();
        });
        return left;
    }

    private JPanel buildRight() {
        JPanel right = Theme.card(new BorderLayout(0, 12));
        JPanel text = new JPanel(new GridLayout(2, 1, 0, 4));
        text.setOpaque(false);
        text.add(detailTitle);
        text.add(detailInfo);
        // Play sits next to the playlist title so it never gets pushed off a narrow window
        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        top.add(text, BorderLayout.CENTER);
        JPanel playWrap = new JPanel(new GridBagLayout());
        playWrap.setOpaque(false);
        playWrap.add(play);
        top.add(playWrap, BorderLayout.EAST);
        right.add(top, BorderLayout.NORTH);

        JPanel emptyPanel = new JPanel(new GridBagLayout());
        emptyPanel.setOpaque(false);
        emptyPanel.add(detailEmpty);

        songList.setFont(Theme.BODY);
        songList.setFixedCellHeight(32);
        songList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        songList.setSelectionBackground(Theme.ACCENT_LIGHT);
        songList.setSelectionForeground(Theme.TEXT);
        songList.setCellRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                Song song = (Song) v;
                String text = (i + 1) + ".  " + song.getTitle() + "  -  " + song.getArtist();
                JLabel c = (JLabel) super.getListCellRendererComponent(l, text, i, s, false);
                c.setBorder(new EmptyBorder(0, 8, 0, 8));
                c.setToolTipText(song.toString());
                return c;
            }
        });
        songList.addListSelectionListener(e -> updateButtons());
        JScrollPane songScroll = new JScrollPane(songList);
        songScroll.setBorder(BorderFactory.createEmptyBorder());

        middle.setOpaque(false);
        middle.add(emptyPanel, "empty");
        middle.add(songScroll, "songs");
        right.add(middle, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.setOpaque(false);
        buttons.add(addSong);
        buttons.add(Box.createHorizontalStrut(8));
        buttons.add(removeSong);
        right.add(buttons, BorderLayout.SOUTH);

        addSong.addActionListener(e -> addSongs());
        removeSong.addActionListener(e -> removeSongs());
        play.addActionListener(e -> playSelected());
        return right;
    }

    private void createPlaylist() {
        String name = nameField.getText().trim();
        if (!InputCheck.isValidPlaylistName(name)) {
            Theme.showStatus(status, "Playlist name is required (max " + InputCheck.MAX_PLAYLIST + " characters).", true);
            return;
        }
        // Duplicate-name check walks the list of playlists, O(p)
        for (Object o : allPlaylists.toArray()) {
            if (((Playlist) o).getPlaylistName().equalsIgnoreCase(name)) {
                Theme.showStatus(status, "You already have a playlist named \"" + name + "\".", true);
                return;
            }
        }
        Playlist p = new Playlist(name);
        allPlaylists.addFirst(p); // O(1) at head
        playlists.add(0, p);
        nameField.setText("");
        leftCards.show(leftBody, "list");
        list.setSelectedIndex(0);
        count.setText(allPlaylists.size() + (allPlaylists.size() == 1 ? " playlist" : " playlists"));
        Theme.showStatus(status, "Created playlist \"" + name + "\".", false);
    }

    private void showDetails() {
        Playlist p = list.getSelectedValue();
        songModel.clear();
        if (p == null) {
            detailTitle.setText("No playlist selected");
            detailInfo.setText(" ");
            detailEmpty.setText("Select a playlist on the left to see its songs.");
            middleCards.show(middle, "empty");
            updateButtons();
            return;
        }
        detailTitle.setText(p.getPlaylistName());
        Song[] songs = p.getSongs();
        double total = 0;
        for (Song s : songs) {
            songModel.addElement(s);
            total += s.getDuration();
        }
        int minutes = (int) Math.round(total / 60.0);
        detailInfo.setText(songs.length + (songs.length == 1 ? " song" : " songs") + (songs.length > 0 ? ", about " + minutes + " min" : ""));
        if (songs.length == 0) {
            detailEmpty.setText("<html><div style='text-align:center'>This playlist is empty.<br>Click + Add Song to add songs from your library.</div></html>");
            middleCards.show(middle, "empty");
        } else {
            middleCards.show(middle, "songs");
        }
        list.repaint();
        updateButtons();
    }

    private void updateButtons() {
        Playlist p = list.getSelectedValue();
        addSong.setEnabled(p != null);
        removeSong.setEnabled(p != null && songList.getSelectedIndex() != -1);
        play.setEnabled(p != null && p.size() > 0);
    }

    // Opens a picker over the library. Typing filters the songs by title or artist (linear scan, O(n)).
    private void addSongs() {
        Playlist p = list.getSelectedValue();
        if (p == null) return;

        // Show the library A-Z using our merge sort, O(n log n)
        Object[] raw = library.getSongs();
        Song[] unsorted = new Song[raw.length];
        for (int i = 0; i < raw.length; i++) unsorted[i] = (Song) raw[i];
        Song[] all = MergeSort.sortByTitle(unsorted);
        DefaultListModel<Song> results = new DefaultListModel<>();
        JList<Song> picker = new JList<>(results);
        picker.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        picker.setFont(Theme.BODY);
        picker.setVisibleRowCount(12);
        picker.setCellRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                Song song = (Song) v;
                String text = song.getTitle() + "  -  " + song.getArtist() + "  (" + song.getFormattedDuration() + ")";
                return super.getListCellRendererComponent(l, text, i, s, f);
            }
        });
        JTextField filter = Theme.field("Filter by title or artist");
        Runnable apply = () -> {
            String q = filter.getText().trim().toLowerCase();
            results.clear();
            for (Song s : all) {
                if (q.isEmpty() || s.getTitle().toLowerCase().contains(q) || s.getArtist().toLowerCase().contains(q)) {
                    results.addElement(s);
                }
            }
        };
        filter.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { apply.run(); }
            public void removeUpdate(DocumentEvent e) { apply.run(); }
            public void changedUpdate(DocumentEvent e) { apply.run(); }
        });
        apply.run();

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.add(Theme.label("Select one or more songs (Ctrl/Cmd-click for several):", Theme.BODY, Theme.MUTED), BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.add(filter, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(picker);
        sp.setPreferredSize(new Dimension(520, 320));
        center.add(sp, BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);

        int choice = JOptionPane.showConfirmDialog(this, panel, "Add songs to \"" + p.getPlaylistName() + "\"",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) return;

        java.util.List<Song> chosen = picker.getSelectedValuesList();
        if (chosen.isEmpty()) {
            Theme.showStatus(status, "No songs selected.", true);
            return;
        }
        int added = 0, skipped = 0;
        for (Song s : chosen) {
            if (p.addSong(s)) added++; else skipped++;
        }
        showDetails();
        String msg = "Added " + added + (added == 1 ? " song" : " songs") + " to \"" + p.getPlaylistName() + "\".";
        if (skipped > 0) msg += " Skipped " + skipped + " already in the playlist.";
        Theme.showStatus(status, msg, false);
    }

    private void removeSongs() {
        Playlist p = list.getSelectedValue();
        java.util.List<Song> selected = songList.getSelectedValuesList();
        if (p == null || selected.isEmpty()) {
            Theme.showStatus(status, "Select a song in the playlist to remove.", true);
            return;
        }
        for (Song s : selected) {
            p.removeSong(s);
        }
        showDetails();
        Theme.showStatus(status, "Removed " + selected.size() + (selected.size() == 1 ? " song" : " songs") + " from \"" + p.getPlaylistName() + "\".", false);
    }

    private void playSelected() {
        Playlist p = list.getSelectedValue();
        if (p == null || p.size() == 0) {
            Theme.showStatus(status, "Add songs to the playlist before playing it.", true);
            return;
        }
        onPlay.accept(p);
    }
}
