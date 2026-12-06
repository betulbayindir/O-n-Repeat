import java.util.Comparator;

public class SongLibrary {

    private SinglyLinkedList<Song> songs;
    private AVLTree<Song> titleTree;

    public SongLibrary() {
        this.songs = new SinglyLinkedList<>();

        // Compare by title (case-insensitive), tie-break by songID so duplicate titles are kept
        Comparator<Song> titleComparator = (a, b) -> {
            int cmp = a.getTitle().compareToIgnoreCase(b.getTitle());
            if (cmp != 0) {
                return cmp;
            }
            return Integer.compare(a.getSongID(), b.getSongID());
        };

        this.titleTree = new AVLTree<>(titleComparator);
    }

    public void addSong(Song song) {
        songs.addLast(song);
        titleTree.insert(song);
    }

    public void removeSong(Song song) {
        songs.remove(song);
        titleTree.remove(song);
    }

    public Object[] getSongs() {
        return songs.toArray();
    }

    public int size() {
        return songs.size();
    }

    public SinglyLinkedList<Song> getSongList() {
        return songs;
    }

    public AVLTree<Song> getTitleTree() {
        return titleTree;
	}

    //search song by the title
	public Song findSongByTitle(String title) {

		Song searchSong = new Song(0, title, "", "", "", 0);

		Comparator<Song> titleSearchComparator = (a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle());

		return titleTree.find(searchSong, titleSearchComparator);
	}
}