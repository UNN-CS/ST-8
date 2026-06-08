import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CdCaseDataReaderTest {

    private final CdCaseDataReader reader = new CdCaseDataReader();

    @Test
    void readsValidDataFile(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("data.txt");
        Files.writeString(file, """
                Pink Floyd
                The Dark Side of the Moon
                Speak to Me
                Breathe
                """);

        CdCaseData data = reader.read(file);

        assertEquals("Pink Floyd", data.getArtist());
        assertEquals("The Dark Side of the Moon", data.getTitle());
        assertEquals(List.of("Speak to Me", "Breathe"), data.getTracks());
    }

    @Test
    void rejectsEmptyFile(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("data.txt");
        Files.writeString(file, "");

        assertThrows(IllegalArgumentException.class, () -> reader.read(file));
    }

    @Test
    void rejectsMissingAlbumTitle(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("data.txt");
        Files.writeString(file, "Artist only\n");

        assertThrows(IllegalArgumentException.class, () -> reader.read(file));
    }

    @Test
    void rejectsTooManyTracks(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("data.txt");
        StringBuilder content = new StringBuilder("Artist\nAlbum\n");
        for (int i = 1; i <= AppConfig.MAX_TRACKS + 1; i++) {
            content.append("Track ").append(i).append('\n');
        }
        Files.writeString(file, content.toString());

        assertThrows(IllegalArgumentException.class, () -> reader.read(file));
    }
}
