
// A named playlist. Songs are stored in our SinglyLinkedList<Song>.
// For playback the list is copied once into an array (playbackArray) so that
// Next, Repeat and Shuffle work by index in O(1) instead of walking the list.
public class Playlist {

    // Playlist name
    private String playlistName;

    // Linked list to store songs
    private SinglyLinkedList<Song> songs;

    // Array used for playback
    private Song[] playbackArray;

    // Current position in the array
    private int currentIndex;

    // Constructor
    public Playlist(String playlistName) {
        this.playlistName = playlistName;
        songs = new SinglyLinkedList<>();
        playbackArray = new Song[0];
        currentIndex = 0;
    }

    // Returns playlist name
    public String getPlaylistName() {
        return playlistName;
    }

    // Number of songs in the playlist, O(1)
    public int size() {
        return songs.size();
    }

    // True if the song is already in the playlist, O(n) linear scan
    public boolean contains(Song song) {
        for (Object o : songs.toArray()) {
            if (o.equals(song)) {
                return true;
            }
        }
        return false;
    }

    // Adds a song to the end of the playlist, O(1) using the tail pointer
    // (plus an O(n) duplicate check). Returns false if the song is null or already there.
    public boolean addSong(Song song) {
        if (song == null || contains(song)) {
            return false;
        }
        songs.addLast(song);
        return true;
    }

    // Removes a song from the playlist, O(n) to find it in the list
    public void removeSong(Song song) {
        songs.remove(song);
    }

    // Songs in playlist order, O(n)
    public Song[] getSongs() {
        Object[] raw = songs.toArray();
        Song[] result = new Song[raw.length];
        for (int i = 0; i < raw.length; i++) {
            result[i] = (Song) raw[i];
        }
        return result;
    }

    // ---- Playback ----

    // Copies the linked list into the playback array and starts at the first song, O(n)
    public void startPlayback() {
        playbackArray = getSongs();
        currentIndex = 0;
    }

    // Number of songs in the playback queue
    public int queueLength() {
        return playbackArray.length;
    }

    // Song at a position in the playback queue, O(1)
    public Song queueAt(int index) {
        return playbackArray[index];
    }

    // Index of the current song in the playback queue
    public int getCurrentIndex() {
        return currentIndex;
    }

    // The song that is playing now, or null if the queue is empty
    public Song getCurrentSong() {
        if (playbackArray.length == 0) {
            return null;
        }
        return playbackArray[currentIndex];
    }

    // Moves to the next song, O(1).
    // repeatMode: 0 = off, 1 = repeat all, 2 = repeat one.
    // Returns false when repeat is off and we are already on the last song.
    public boolean next(int repeatMode) {
        if (playbackArray.length == 0) {
            return false;
        }
        if (repeatMode == 2) {
            return true; // stay on the same song
        }
        if (repeatMode == 1) {
            currentIndex = (currentIndex + 1) % playbackArray.length; // wraps to the first song
            return true;
        }
        if (currentIndex < playbackArray.length - 1) {
            currentIndex++;
            return true;
        }
        return false;
    }

    // Shuffles the playback queue with Fisher-Yates, O(n), and restarts at the first song.
    // The playlist order itself (the linked list) is not changed.
    public void shuffle(java.util.Random random) {
        for (int i = playbackArray.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Song temp = playbackArray[i];
            playbackArray[i] = playbackArray[j];
            playbackArray[j] = temp;
        }
        currentIndex = 0;
    }

    // Displays playlist songs
    public void displayPlaylist() {
        songs.display();
    }

    @Override
    public String toString() {
        return playlistName;
    }
}
