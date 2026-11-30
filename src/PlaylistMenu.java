
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// Playlists screen: list of playlists on the left, details on the right.
// Creating playlists works. Adding/removing songs waits on the Playlist class.
public class PlaylistMenu extends JPanel {

    private DefaultListModel<String> playlists = new DefaultListModel<>();
    private JList<String> list = new JList<>(playlists);
    private JTextField nameField = Theme.field("New playlist name");
    private JLabel status = Theme.label(" ", Theme.BODY, Theme.MUTED);
    private JLabel count = Theme.label("0 playlists", Theme.BODY, Theme.MUTED);

    private CardLayout leftCards = new CardLayout();
    private JPanel leftBody = new JPanel(leftCards);

    private JLabel detailTitle = Theme.label("No playlist selected", Theme.H2, Theme.TEXT);
    private JLabel detailInfo = Theme.label(" ", Theme.BODY, Theme.MUTED);
    private JLabel detailEmpty = Theme.label("Select a playlist on the left to see its songs.", Theme.BODY, Theme.MUTED);
    private JButton addSong = Theme.primary("+ Add Song");
    private JButton removeSong = Theme.secondary("Remove Song");

    public PlaylistMenu() {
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
        list.setSelectionBackground(Theme.ACCENT_LIGHT);
        list.setSelectionForeground(Theme.TEXT);
        list.setCellRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                JLabel c = (JLabel) super.getListCellRendererComponent(l, v, i, s, false);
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
        list.addListSelectionListener(e -> showDetails());
        return left;
    }

    private JPanel buildRight() {
        JPanel right = Theme.card(new BorderLayout(0, 12));
        JPanel text = new JPanel(new GridLayout(2, 1, 0, 4));
        text.setOpaque(false);
        text.add(detailTitle);
        text.add(detailInfo);
        right.add(text, BorderLayout.NORTH);

        JPanel middle = new JPanel(new GridBagLayout());
        middle.setOpaque(false);
        middle.add(detailEmpty);
        right.add(middle, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.setOpaque(false);
        buttons.add(addSong);
        buttons.add(Box.createHorizontalStrut(8));
        buttons.add(removeSong);
        // TODO: enable once the Playlist class (SinglyLinkedList<Song>) is connected
        addSong.setEnabled(false);
        removeSong.setEnabled(false);
        addSong.setToolTipText("Coming soon");
        removeSong.setToolTipText("Coming soon");
        right.add(buttons, BorderLayout.SOUTH);
        return right;
    }

    private void createPlaylist() {
        String name = nameField.getText().trim();
        if (!InputCheck.isValidPlaylistName(name)) {
            Theme.showStatus(status, "Playlist name is required (max " + InputCheck.MAX_PLAYLIST + " characters).", true);
            return;
        }
        for (int i = 0; i < playlists.size(); i++) {
            if (playlists.get(i).equalsIgnoreCase(name)) {
                Theme.showStatus(status, "You already have a playlist named \"" + name + "\".", true);
                return;
            }
        }
        // TODO: create a Playlist object (SinglyLinkedList<Song>, O(1) at head)
        playlists.add(0, name);
        nameField.setText("");
        leftCards.show(leftBody, "list");
        list.setSelectedIndex(0);
        count.setText(playlists.size() + (playlists.size() == 1 ? " playlist" : " playlists"));
        Theme.showStatus(status, "Created playlist \"" + name + "\".", false);
    }

    private void showDetails() {
        String name = list.getSelectedValue();
        if (name == null) return;
        detailTitle.setText(name);
        detailInfo.setText("0 songs");
        detailEmpty.setText("<html><div style='text-align:center'>This playlist is empty.<br>Adding songs is coming soon.</div></html>");
    }
}
