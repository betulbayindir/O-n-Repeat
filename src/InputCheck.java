
// Input validation used by the menus, kept separate so TestDriver can test it.
public class InputCheck {

    public static final int MAX_TITLE = 100;
    public static final int MAX_PLAYLIST = 30;

    // song titles and artist names: required, not just spaces, max 100 chars
    public static boolean isValidTitle(String s) {
        return s != null && !s.trim().isEmpty() && s.trim().length() <= MAX_TITLE;
    }

    // playlist names: required, max 30 chars
    public static boolean isValidPlaylistName(String s) {
        return s != null && !s.trim().isEmpty() && s.trim().length() <= MAX_PLAYLIST;
    }
}
