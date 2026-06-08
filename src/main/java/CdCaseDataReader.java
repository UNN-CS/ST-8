import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class CdCaseDataReader {

    public CdCaseData read(Path filePath) throws IOException {
        if (!Files.exists(filePath)) {
            throw new IOException("Input file not found: " + filePath);
        }

        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    lines.add(line);
                }
            }
        }

        if (lines.size() < 2) {
            throw new IllegalArgumentException(
                    "Input file must contain artist, album title and at least one track");
        }

        String artist = lines.get(0);
        String title = lines.get(1);
        List<String> tracks = lines.subList(2, lines.size());

        if (artist.isEmpty() || title.isEmpty()) {
            throw new IllegalArgumentException("Artist and album title must not be empty");
        }

        if (tracks.isEmpty()) {
            throw new IllegalArgumentException("Track list must not be empty");
        }

        if (tracks.size() > AppConfig.MAX_TRACKS) {
            throw new IllegalArgumentException(
                    "Track count exceeds site limit: " + AppConfig.MAX_TRACKS);
        }

        return new CdCaseData(artist, title, tracks);
    }
}
