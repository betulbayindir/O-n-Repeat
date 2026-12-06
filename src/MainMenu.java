
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;

// Main window for O(n) Repeat. The main menu is a sidebar that stays visible,
// so the user can switch screens in one click and always sees where they are.
public class MainMenu extends JFrame {

    private CardLayout cards = new CardLayout();
    private JPanel screens = new JPanel(cards);
    private Map<String, Theme.NavButton> navItems = new LinkedHashMap<>();

    public MainMenu() {
        super("O(n) Repeat");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 600);
        setMinimumSize(new Dimension(820, 520));
        setLocationRelativeTo(null);

        // Load the song data into our own data structures
        SongLibrary library = loadLibrary();

        screens.add(new LibraryMenu(library), "library");
        // Clicking Play on a playlist loads it into Now Playing and switches screens
        PlaybackMenu playback = new PlaybackMenu(library);
        screens.add(new PlaylistMenu(library, p -> {
            playback.play(p);
            showScreen("playback");
        }), "playlists");
        screens.add(playback, "playback");

        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        add(screens, BorderLayout.CENTER);
        showScreen("library");
    }

    public void showScreen(String name) {
        cards.show(screens, name);
        for (String key : navItems.keySet()) {
            navItems.get(key).setSelectedItem(key.equals(name));
        }
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(Theme.SIDEBAR);
        side.setPreferredSize(new Dimension(210, 0));

        JLabel name = Theme.label("O(n) Repeat", new Font("SansSerif", Font.BOLD, 20), Color.WHITE);
        name.setBorder(new EmptyBorder(28, 24, 2, 0));
        JLabel tag = Theme.label("Playlist Manager", Theme.SMALL, Theme.SIDEBAR_TEXT);
        tag.setBorder(new EmptyBorder(0, 24, 28, 0));
        side.add(name);
        side.add(tag);

        addNav(side, "library", "Library");
        addNav(side, "playlists", "Playlists");
        addNav(side, "playback", "Now Playing");

        side.add(Box.createVerticalGlue());
        JLabel version = Theme.label("Group 9 \u00B7 COP3530", Theme.SMALL, new Color(0x7D828A));
        version.setBorder(new EmptyBorder(0, 24, 20, 0));
        side.add(version);
        return side;
    }

    private void addNav(JPanel side, String key, String text) {
        Theme.NavButton b = new Theme.NavButton(text);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.addActionListener(e -> showScreen(key));
        navItems.put(key, b);
        side.add(b);
    }

    // Loads songs.csv into a SongLibrary (linked list + AVL tree).
    // Uses songs.csv next to the JAR or in data/, otherwise the copy inside the JAR.
    private SongLibrary loadLibrary() {
        SongLibrary library = new SongLibrary();
        try {
            // Look next to the JAR first, then in the repo's data folder
            String path = new File("songs.csv").exists() ? "songs.csv" : "data/songs.csv";
            if (!new File(path).exists()) {
                InputStream in = MainMenu.class.getResourceAsStream("/songs.csv");
                if (in == null) {
                    throw new Exception("songs.csv not found");
                }
                File temp = File.createTempFile("songs", ".csv");
                temp.deleteOnExit();
                Files.copy(in, temp.toPath(), StandardCopyOption.REPLACE_EXISTING);
                in.close();
                path = temp.getPath();
            }
            int count = SongCSVLoader.loadSongs(path, library, 2000);
            System.out.println("Loaded " + count + " songs into SongLibrary");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Could not load songs.csv: " + e.getMessage(),
                    "Data error", JOptionPane.ERROR_MESSAGE);
        }
        return library;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainMenu().setVisible(true));
    }
}
