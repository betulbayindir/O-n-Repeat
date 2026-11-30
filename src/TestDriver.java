
// Console tests for the UI input checks. Run before launching the GUI.
// More tests get added here as the data structures are connected.
public class TestDriver {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("=== InputCheck.isValidTitle ===");
        check("normal title", InputCheck.isValidTitle("Levitating"), true);
        check("empty string", InputCheck.isValidTitle(""), false);
        check("only spaces", InputCheck.isValidTitle("   "), false);
        check("null", InputCheck.isValidTitle(null), false);
        check("exactly 100 chars", InputCheck.isValidTitle("a".repeat(100)), true);
        check("101 chars", InputCheck.isValidTitle("a".repeat(101)), false);

        System.out.println("=== InputCheck.isValidPlaylistName ===");
        check("normal name", InputCheck.isValidPlaylistName("Gym Mix"), true);
        check("empty string", InputCheck.isValidPlaylistName(""), false);
        check("exactly 30 chars", InputCheck.isValidPlaylistName("b".repeat(30)), true);
        check("31 chars", InputCheck.isValidPlaylistName("b".repeat(31)), false);

        System.out.println("=== Repeat All index wrap ===");
        int size = 3, current = 2;
        check("last song wraps to 0", (current + 1) % size == 0, true);

        System.out.println();
        System.out.println("Passed: " + passed + "  Failed: " + failed);
    }

    private static void check(String name, boolean actual, boolean expected) {
        if (actual == expected) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name + " (expected " + expected + ", got " + actual + ")");
        }
    }
}
