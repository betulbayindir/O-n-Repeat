
public class Playlist {
	
	// Playlist name
    private String playlistName;

    // Linked list to store songs
    private SinglyLinkedList<Song> songs;

    // Current song being played
    private Song currentSong;

    // Array used for playback
    private Song[] playbackArray;

    // Current position in the array
    private int currentIndex;

    // Constructor
    public Playlist(String playlistName) {

        this.playlistName = playlistName;

        songs = new SinglyLinkedList<>();

        currentSong = null;

        playbackArray = null;

        currentIndex = 0;
    }

    // Returns playlist name
    public String getPlaylistName() {
        return playlistName;
    }

    // Adds a song to the playlist
    public void addSong(Song song) {
        songs.addLast(song);
    }

    // Removes a song from the playlist
    public void removeSong(Song song) {
        songs.remove(song);
    }

    // Displays playlist songs
    public void displayPlaylist() {
        songs.display();
    }
}
