
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// Now Playing screen. Plays the playlist chosen on the Playlists screen.
// The Playlist copies its linked list into an array, so Next, Repeat and Shuffle are O(1)/O(n) by index.
// Before any playlist is chosen, it plays the first songs of the library so the screen is never empty.
//
// NEW (simulated playback): The data set has no audio, so playback is simulated: a javax.swing.Timer ticks on the
// Swing thread, moves a progress bar through the song's duration (from songs.csv), and
// goes to the next song (following the Repeat mode) when the song ends.
public class PlaybackMenu extends JPanel {

	private static final int DEFAULT_QUEUE = 10;
	// NEW: simulated playback settings
	private static final int TICK_MS = 250;          // timer fires 4 times a second
	private static final int[] SPEEDS = {1, 2, 5, 10, 50}; // faster speeds make long songs demo-friendly

	private Playlist playing;
	private int repeatMode = 0; // 0 = off, 1 = all, 2 = one
	private String[] repeatNames = {"Repeat: Off", "Repeat: All", "Repeat: One"};
	private java.util.Random random = new java.util.Random();

	// NEW: simulated playback state
	private Timer timer = new Timer(TICK_MS, e -> tick());
	private double elapsed = 0;   // seconds into the current song
	private int speedIndex = 0;   // index into SPEEDS

	private JLabel subtitle = Theme.label(" ", Theme.BODY, Theme.MUTED);
	private JLabel songTitle = Theme.label("", new Font("SansSerif", Font.BOLD, 28), Theme.TEXT);
	private JLabel songArtist = Theme.label("", new Font("SansSerif", Font.PLAIN, 16), Theme.MUTED);
	private JLabel position = Theme.label("", Theme.SMALL, Theme.MUTED);
	private JLabel status = Theme.label(" ", Theme.BODY, Theme.MUTED);
	// NEW: progress bar, time labels, Play/Pause and Speed buttons
	private JLabel elapsedLabel = Theme.label("0:00", Theme.SMALL, Theme.MUTED);
	private JLabel totalLabel = Theme.label("0:00", Theme.SMALL, Theme.MUTED);
	private JProgressBar progress = new JProgressBar(0, 1000);
	private JButton playPause = Theme.primary("Play");
	private JButton next = Theme.primary("Next  >");
	private JButton shuffle = Theme.secondary("Shuffle");
	private JButton repeatBtn = Theme.secondary(repeatNames[0]);
	private JButton speedBtn = Theme.secondary("Speed: 1x");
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

		// Default queue: the first songs from the library, paused until the user clicks Play
		Playlist starter = new Playlist("Library");
		Object[] songs = library.getSongs();
		for (int i = 0; i < songs.length && i < DEFAULT_QUEUE; i++) {
			starter.addSong((Song) songs[i]);
		}
		play(starter);
		pause(); // NEW: start paused until the user clicks Play
		status.setText(" ");
	}

	// Starts playing a playlist from its first song
	public void play(Playlist playlist) {
		playing = playlist;
		playing.startPlayback();
		subtitle.setText("Playing \"" + playing.getPlaylistName() + "\"");
		Theme.showStatus(status, "Now playing \"" + playing.getPlaylistName() + "\".", false);
		elapsed = 0; // NEW
		resume();    // NEW: start the timer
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

		// NEW: progress row: 1:23 [=====-----] 4:35
		progress.setPreferredSize(new Dimension(260, 8));
		progress.setForeground(Theme.ACCENT);
		progress.setBackground(Theme.BORDER);
		progress.setBorderPainted(false);
		JPanel progressRow = new JPanel(new BorderLayout(10, 0));
		progressRow.setOpaque(false);
		progressRow.add(elapsedLabel, BorderLayout.WEST);
		progressRow.add(progress, BorderLayout.CENTER);
		progressRow.add(totalLabel, BorderLayout.EAST);
		g.insets = new Insets(16, 0, 0, 0);
		g.fill = GridBagConstraints.HORIZONTAL;
		card.add(progressRow, g);
		g.fill = GridBagConstraints.NONE;

		// CHANGED: buttons are now two rows (Play/Pause + Next, then Shuffle, Repeat, Speed)
		JPanel mainControls = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
		mainControls.setOpaque(false);
		playPause.setPreferredSize(new Dimension(100, playPause.getPreferredSize().height));
		mainControls.add(playPause);
		mainControls.add(next);
		g.insets = new Insets(20, 0, 0, 0);
		card.add(mainControls, g);

		JPanel modeControls = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
		modeControls.setOpaque(false);
		modeControls.add(shuffle);
		modeControls.add(repeatBtn);
		modeControls.add(speedBtn);
		g.insets = new Insets(10, 0, 0, 0);
		card.add(modeControls, g);

		playPause.addActionListener(e -> togglePlay()); // NEW
		next.addActionListener(e -> next());
		shuffle.addActionListener(e -> shuffleSongs());
		// one button cycles through the three repeat modes,
		// so the user can never turn on two modes at once
		repeatBtn.addActionListener(e -> {
			repeatMode = (repeatMode + 1) % 3;
			repeatBtn.setText(repeatNames[repeatMode]);
		});
		// NEW: Speed cycles 1x -> 2x -> 5x -> 10x -> 50x
		speedBtn.addActionListener(e -> {
			speedIndex = (speedIndex + 1) % SPEEDS.length;
			speedBtn.setText("Speed: " + SPEEDS[speedIndex] + "x");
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

	// ---- NEW: Simulated playback (togglePlay, resume, pause, tick, songEnded, updateProgress, formatTime) ----

	private void togglePlay() {
		if (timer.isRunning()) {
			pause();
		} else {
			if (playing == null || playing.getCurrentSong() == null) {
				Theme.showStatus(status, "Nothing to play. Choose a playlist on the Playlists screen.", true);
				return;
			}
			resume();
		}
	}

	private void resume() {
		if (playing == null || playing.getCurrentSong() == null) return;
		timer.start();
		playPause.setText("Pause");
	}

	private void pause() {
		timer.stop();
		playPause.setText("Play");
	}

	// Called by the timer every TICK_MS milliseconds while playing
	private void tick() {
		Song current = playing == null ? null : playing.getCurrentSong();
		if (current == null) {
			pause();
			return;
		}
		elapsed += (TICK_MS / 1000.0) * SPEEDS[speedIndex];
		if (elapsed >= current.getDuration()) {
			songEnded();
		} else {
			updateProgress();
		}
	}

	// The current song reached its end: move on the same way the Next button does
	private void songEnded() {
		elapsed = 0;
		if (!playing.next(repeatMode)) {
			// Repeat is off and this was the last song: stop at the end of it
			elapsed = playing.getCurrentSong().getDuration();
			pause();
			Theme.showStatus(status, "Finished \"" + playing.getPlaylistName() + "\". Set Repeat to All to keep playing.", false);
		} else {
			status.setText(" ");
		}
		refresh();
	}

	private void updateProgress() {
		Song current = playing == null ? null : playing.getCurrentSong();
		if (current == null || current.getDuration() <= 0) {
			progress.setValue(0);
			elapsedLabel.setText("0:00");
			totalLabel.setText("0:00");
			return;
		}
		double shown = Math.min(elapsed, current.getDuration());
		progress.setValue((int) (1000 * shown / current.getDuration()));
		totalLabel.setText(current.getFormattedDuration());
		// at the very end show the same time as the total (the total is rounded, elapsed is not)
		elapsedLabel.setText(shown >= current.getDuration() ? totalLabel.getText() : formatTime(shown));
	}

	private static String formatTime(double seconds) {
		int total = (int) seconds;
		return String.format("%d:%02d", total / 60, total % 60);
	}

	// ---- Buttons (end of the new section) ----

	private void next() {
		if (playing == null || playing.queueLength() == 0) {
			Theme.showStatus(status, "Nothing to play. Choose a playlist on the Playlists screen.", true);
			return;
		}
		boolean moved = playing.next(repeatMode);
		if (!moved) {
			Theme.showStatus(status, "End of the queue. Set Repeat to All to keep playing.", true);
			return; // CHANGED: stay on the last song, keep its progress
		}
		elapsed = 0; // NEW: the next song (or the same one, on Repeat One) starts from 0:00
		if (repeatMode == 2) {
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
			updateProgress(); // NEW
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
		updateProgress(); // NEW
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
		elapsed = 0; // NEW
		refresh();
		Theme.showStatus(status, "Queue shuffled!", false);
	}
}
