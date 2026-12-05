import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class SongCSVLoader {

    public static int loadSongs(String filePath, SongLibrary library, int maxSongs) throws IOException {
        int loaded = 0;
        int nextId = 1;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8))) {

            // Skip header row: Artist,Album Name,Track Name,Duration (s),Genre
            String line = reader.readLine();
            if (line == null) {
                return 0;
            }

            while ((line = reader.readLine()) != null && loaded < maxSongs) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                List<String> fields = parseCSVLine(line);
                if (fields.size() < 5) {
                    continue;
                }

                String artist = fields.get(0);
                String album = fields.get(1);
                String title = fields.get(2);
                String durationText = fields.get(3).replace(",", "");
                String genre = fields.get(4);

                double duration = 0.0;
                try {
                    duration = Double.parseDouble(durationText);
                } catch (NumberFormatException ignored) {
                    // Keep 0.0 if a duration field is malformed
                }

                Song song = new Song(nextId++, title, artist, album, genre, duration);
                library.addSong(song);
                loaded++;
            }
        }

        return loaded;
    }

    // Quote-aware CSV parser: handles commas inside quotes and escaped "" quotes
    private static List<String> parseCSVLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++; // Skip the second quote of an escaped pair
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                fields.add(current.toString().trim());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }

        fields.add(current.toString().trim());
        return fields;
    }
}