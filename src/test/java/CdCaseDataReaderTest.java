import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CdCaseDataReaderTest {

    private final CdCaseDataReader reader = new CdCaseDataReader();

    @Test
    void readsValidFile(@TempDir Path tmp) throws IOException {
        Path file = tmp.resolve("data.txt");
        Files.writeString(file, "Pink Floyd\nThe Wall\nAnother Brick in the Wall\nComfortably Numb\n");

        CdCaseData data = reader.read(file);

        assertEquals("Pink Floyd", data.getArtist());
        assertEquals("The Wall", data.getAlbumTitle());
        assertEquals(List.of("Another Brick in the Wall", "Comfortably Numb"), data.getTracks());
    }

    @Test
    void throwsWhenFileMissing() {
        Path missing = Path.of("nonexistent/data.txt");
        assertThrows(IllegalArgumentException.class, () -> reader.read(missing));
    }

    @Test
    void throwsWhenTooFewLines(@TempDir Path tmp) throws IOException {
        Path file = tmp.resolve("data.txt");
        Files.writeString(file, "Pink Floyd\nThe Wall\n");

        assertThrows(IllegalArgumentException.class, () -> reader.read(file));
    }

    @Test
    void throwsWhenTooManyTracks(@TempDir Path tmp) throws IOException {
        Path file = tmp.resolve("data.txt");
        StringBuilder sb = new StringBuilder("Artist\nAlbum\n");
        for (int i = 0; i < 19; i++) {
            sb.append("Track ").append(i + 1).append("\n");
        }
        Files.writeString(file, sb.toString());

        assertThrows(IllegalArgumentException.class, () -> reader.read(file));
    }

    @Test
    void ignoresBlankLines(@TempDir Path tmp) throws IOException {
        Path file = tmp.resolve("data.txt");
        Files.writeString(file, "Artist\n\nAlbum\n\nTrack 1\n");

        CdCaseData data = reader.read(file);
        assertEquals("Artist", data.getArtist());
        assertEquals("Album", data.getAlbumTitle());
        assertEquals(List.of("Track 1"), data.getTracks());
    }
}
