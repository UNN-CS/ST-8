import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DownloadWaiterTest {

    private final DownloadWaiter downloadWaiter = new DownloadWaiter();

    @Test
    void waitsForPdfFile(@TempDir Path tempDir) throws IOException {
        Path pdf = tempDir.resolve("cover.pdf");
        Files.writeString(pdf, "pdf");

        Path found = downloadWaiter.waitForPdf(
                tempDir,
                Duration.ofSeconds(2),
                Duration.ofMillis(100));

        assertEquals(pdf, found);
    }

    @Test
    void renamesLatestPdfToOutputName(@TempDir Path tempDir) throws IOException {
        Path pdf = tempDir.resolve("generated.pdf");
        Files.writeString(pdf, "pdf");

        Path output = downloadWaiter.renameToOutput(tempDir, "cd.pdf");

        assertEquals(tempDir.resolve("cd.pdf"), output);
        assertTrue(Files.exists(output));
    }
}
