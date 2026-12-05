import java.util.Objects;

public class Song {

    private int songID;
    private String title;
    private String artist;
    private String album;
    private String genre;
    private double duration; // in seconds

    public Song(int songID, String title, String artist, String album, String genre, double duration) {
        this.songID = songID;
        this.title = title;
        this.artist = artist;
        this.album = album;
        this.genre = genre;
        this.duration = duration;
    }

    public int getSongID() {
        return songID;
    }

    public String getTitle() {
        return title;
    }

    public String getArtist() {
        return artist;
    }

    public String getAlbum() {
        return album;
    }

    public String getGenre() {
        return genre;
    }

    public double getDuration() {
        return duration;
    }

    public String getFormattedDuration() {
        int totalSeconds = (int) Math.round(duration);
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Song)) {
            return false;
        }
        Song other = (Song) obj;
        return this.songID == other.songID;
    }

    @Override
    public int hashCode() {
        return Objects.hash(songID);
    }

    @Override
    public String toString() {
        return title + " - " + artist + " (" + getFormattedDuration() + ")";
    }
}