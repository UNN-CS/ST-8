import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CdCaseDataReader {

    private static final int MAX_TRACKS = 18;

    public CdCaseData read(Path filePath) throws IOException {
        if (!Files.exists(filePath)) {
            throw new IllegalArgumentException("Data file not found: " + filePath);
        }

        List<String> nonEmpty = new ArrayList<>();
        for (String line : Files.readAllLines(filePath)) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
                nonEmpty.add(trimmed);
            }
        }

        if (nonEmpty.size() < 3) {
            throw new IllegalArgumentException(
                "Input file must contain artist, album title and at least one track"
            );
        }

        String artist = nonEmpty.get(0);
        String albumTitle = nonEmpty.get(1);
        List<String> tracks = nonEmpty.subList(2, nonEmpty.size());

        if (tracks.size() > MAX_TRACKS) {
            throw new IllegalArgumentException(
                "Too many tracks: " + tracks.size() + " (max " + MAX_TRACKS + ")"
            );
        }

        return new CdCaseData(artist, albumTitle, new ArrayList<>(tracks));
    }
}
