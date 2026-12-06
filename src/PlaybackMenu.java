
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// Now Playing screen. Plays the playlist chosen on the Playlists screen.
// The Playlist copies its linked list into an array, so Next, Repeat and Shuffle are O(1)/O(n) by index.
// Before any playlist is chosen, it plays the first songs of the library so the screen is never empty.
public class PlaybackMenu extends JPanel {

	private static final int DEFAULT_QUEUE = 10;

	private Playlist playing;
	private int repeatMode = 0; // 0 = off, 1 = all, 2 = one
	private String[] repeatNames = {"Repeat: Off", "Repeat: All", "Repeat: One"};
	private java.util.Random random = new java.util.Random();

	private JLabel subtitle = Theme.label(" ", Theme.BODY, Theme.MUTED);
	private JLabel songTitle = Theme.label("", new Font("SansSerif", Font.BOLD, 28), Theme.TEXT);
	private JLabel songArtist = Theme.label("", new Font("SansSerif", Font.PLAIN, 16), Theme.MUTED);
	private JLabel position = Theme.label("", Theme.SMALL, Theme.MUTED);
	private JLabel status = Theme.label(" ", Theme.BODY, Theme.MUTED);
	private JButton repeatBtn = Theme.secondary(repeatNames[0]);
	private JButton shuffle = Theme.secondary("Shuffle");
	private JButton next = Theme.primary("Next  >");
	private DefaultListModel<String> upNext = new DefaultListModel<>();
	private JList<String> upNextList = new JList<>(upNext);

	public PlaybackMenu(SongLibrary library) {
		setLayout(new BorderLayout(0, 16));
		setBackground(Theme.BG);
		setBorder(new EmptyBorder(28, 32, 24, 32));

		add(Theme.header("Now Playing", subtitle), BorderLayout.NORTH);

		JPanel body = new JPanel(new BorderLayout(16, 0));
		body.setOpaque(false);
		body.add(buildPlayer(), BorderLayout.CENTER);
		body.add(buildQueue(), BorderLayout.EAST);
		add(body, BorderLayout.CENTER);
		add(status, BorderLayout.SOUTH);

		// Default queue: the first songs from the library
		Playlist starter = new Playlist("Library");
		Object[] songs = library.getSongs();
		for (int i = 0; i < songs.length && i < DEFAULT_QUEUE; i++) {
			starter.addSong((Song) songs[i]);
		}
		play(starter);
		status.setText(" ");
	}

	// Starts playing a playlist from its first song
	public void play(Playlist playlist) {
		playing = playlist;
		playing.startPlayback();
		subtitle.setText("Playing \"" + playing.getPlaylistName() + "\"");
		Theme.showStatus(status, "Now playing \"" + playing.getPlaylistName() + "\".", false);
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
		controls.add(shuffle);
		controls.add(next);
		controls.add(repeatBtn);
		g.insets = new Insets(24, 0, 0, 0);
		card.add(controls, g);

		shuffle.addActionListener(e -> shuffleSongs());
		next.addActionListener(e -> next());
		// one button cycles through the three repeat modes,
		// so the user can never turn on two modes at once
		repeatBtn.addActionListener(e -> {
			repeatMode = (repeatMode + 1) % 3;
			repeatBtn.setText(repeatNames[repeatMode]);
		});
		return card;
	}

	private JPanel buildQueue() {
		JPanel card = Theme.card(new BorderLayout(0, 8));
		card.setPreferredSize(new Dimension(260, 0));
		card.add(Theme.label("UP NEXT", Theme.CAPTION, Theme.MUTED), BorderLayout.NORTH);
		upNextList.setFont(Theme.BODY);
		upNextList.setFixedCellHeight(34);
		upNextList.setFocusable(false);
		upNextList.setSelectionBackground(Theme.ACCENT_LIGHT);
		upNextList.setSelectionForeground(Theme.TEXT);
		JScrollPane scroll = new JScrollPane(upNextList);
		scroll.setBorder(BorderFactory.createEmptyBorder());
		card.add(scroll, BorderLayout.CENTER);
		return card;
	}

	private void next() {
		if (playing == null || playing.queueLength() == 0) {
			Theme.showStatus(status, "Nothing to play. Choose a playlist on the Playlists screen.", true);
			return;
		}
		boolean moved = playing.next(repeatMode);
		if (!moved) {
			Theme.showStatus(status, "End of the queue. Set Repeat to All to keep playing.", true);
		} else if (repeatMode == 2) {
			Theme.showStatus(status, "Repeat One is on, replaying \"" + playing.getCurrentSong().getTitle() + "\".", false);
		} else {
			status.setText(" ");
		}
		refresh();
	}

	private void refresh() {
		upNext.clear();
		Song current = playing == null ? null : playing.getCurrentSong();
		if (current == null) {
			songTitle.setText("Nothing playing");
			songArtist.setText("Choose a playlist on the Playlists screen and click Play.");
			position.setText(" ");
			return;
		}
		songTitle.setText(shorten(current.getTitle(), 40));
		songTitle.setToolTipText(current.getTitle());
		songArtist.setText(shorten(current.getArtist(), 50) + "  \u00B7  " + current.getFormattedDuration());
		position.setText("Track " + (playing.getCurrentIndex() + 1) + " of " + playing.queueLength());
		for (int i = 0; i < playing.queueLength(); i++) {
			upNext.addElement("  " + (i + 1) + ".  " + playing.queueAt(i).getTitle());
		}
		upNextList.setSelectedIndex(playing.getCurrentIndex());
		upNextList.ensureIndexIsVisible(playing.getCurrentIndex());
	}

	private static String shorten(String s, int max) {
		return s.length() <= max ? s : s.substring(0, max - 3) + "...";
	}

	// Shuffle the queue using Fisher-Yates (inside Playlist.shuffle)
	private void shuffleSongs() {
		if (playing == null || playing.queueLength() < 2) {
			Theme.showStatus(status, "Need at least two songs to shuffle.", true);
			return;
		}
		playing.shuffle(random);
		refresh();
		Theme.showStatus(status, "Queue shuffled!", false);
	}
}
