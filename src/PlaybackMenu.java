
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// Now Playing screen. Next and repeat modes work on a placeholder queue.
// Shuffle is not connected yet.
public class PlaybackMenu extends JPanel {

    // TODO: replace with the songs from the selected playlist
    private String[][] queue = {
            {"Blinding Lights", "The Weeknd"},
            {"Levitating", "Dua Lipa"},
            {"Bohemian Rhapsody", "Queen"},
            {"Dreams", "Fleetwood Mac"}
    };
    private int current = 0;
    private int repeatMode = 0; // 0 = off, 1 = all, 2 = one
    private String[] repeatNames = {"Repeat: Off", "Repeat: All", "Repeat: One"};

    private JLabel songTitle = Theme.label("", new Font("SansSerif", Font.BOLD, 28), Theme.TEXT);
    private JLabel songArtist = Theme.label("", new Font("SansSerif", Font.PLAIN, 16), Theme.MUTED);
    private JLabel position = Theme.label("", Theme.SMALL, Theme.MUTED);
    private JLabel status = Theme.label(" ", Theme.BODY, Theme.MUTED);
    private JButton repeatBtn = Theme.secondary(repeatNames[0]);
    private DefaultListModel<String> upNext = new DefaultListModel<>();
    private JList<String> upNextList = new JList<>(upNext);

    public PlaybackMenu() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(28, 32, 24, 32));

        add(Theme.header("Now Playing", Theme.label("Placeholder queue until playlists are connected", Theme.BODY, Theme.MUTED)),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);
        body.add(buildPlayer(), BorderLayout.CENTER);
        body.add(buildQueue(), BorderLayout.EAST);
        add(body, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        refresh();
    }

    private JPanel buildPlayer() {
        JPanel card = Theme.card(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.insets = new Insets(4, 0, 4, 0);

        JLabel caption = Theme.label("NOW PLAYING", Theme.CAPTION, Theme.ACCENT);
        card.add(caption, g);
        card.add(songTitle, g);
        card.add(songArtist, g);
        card.add(position, g);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        controls.setOpaque(false);
        JButton shuffle = Theme.secondary("Shuffle");
        JButton next = Theme.primary("Next  >");
        shuffle.setEnabled(false); // TODO: Fisher-Yates shuffle on the playlist array
        shuffle.setToolTipText("Coming soon");
        controls.add(shuffle);
        controls.add(next);
        controls.add(repeatBtn);
        g.insets = new Insets(24, 0, 0, 0);
        card.add(controls, g);

        next.addActionListener(e -> next());
        // one button cycles through the three repeat modes,
        // so the user can never turn on two modes at once
        repeatBtn.addActionListener(e -> {
            repeatMode = (repeatMode + 1) % 3;
            repeatBtn.setText(repeatNames[repeatMode]);
            Theme.showStatus(status, repeatNames[repeatMode] + ".", false);
        });
        return card;
    }

    private JPanel buildQueue() {
        JPanel card = Theme.card(new BorderLayout(0, 8));
        card.setPreferredSize(new Dimension(240, 0));
        card.add(Theme.label("UP NEXT", Theme.CAPTION, Theme.MUTED), BorderLayout.NORTH);
        upNextList.setFont(Theme.BODY);
        upNextList.setFixedCellHeight(34);
        upNextList.setFocusable(false);
        upNextList.setSelectionBackground(Theme.ACCENT_LIGHT);
        upNextList.setSelectionForeground(Theme.TEXT);
        card.add(upNextList, BorderLayout.CENTER);
        return card;
    }

    private void next() {
        if (repeatMode == 2) {
            Theme.showStatus(status, "Repeat One is on, replaying \"" + queue[current][0] + "\".", false);
        } else if (repeatMode == 1) {
            current = (current + 1) % queue.length; // wraps back to the first song, O(1)
            status.setText(" ");
        } else if (current < queue.length - 1) {
            current++;
            status.setText(" ");
        } else {
            Theme.showStatus(status, "End of the queue. Set Repeat to All to keep playing.", true);
        }
        refresh();
    }

    private void refresh() {
        songTitle.setText(queue[current][0]);
        songArtist.setText(queue[current][1]);
        position.setText("Track " + (current + 1) + " of " + queue.length);
        upNext.clear();
        for (int i = 0; i < queue.length; i++) {
            upNext.addElement("  " + (i + 1) + ".  " + queue[i][0]);
        }
        upNextList.setSelectedIndex(current);
    }
}
