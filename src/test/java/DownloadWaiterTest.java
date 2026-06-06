import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class DownloadWaiterTest {

    @Test
    void renamesDownloadedPdf(@TempDir Path dir) throws IOException, InterruptedException {
        Files.writeString(dir.resolve("download.pdf"), "%PDF-1.4 fake content");

        Path result = new DownloadWaiter(dir, Duration.ofSeconds(5)).waitForPdf("cd.pdf");

        assertTrue(Files.exists(result));
        assertEquals("cd.pdf", result.getFileName().toString());
    }

    @Test
    void ignoresCrdownloadFiles(@TempDir Path dir) throws IOException {
        dir.resolve("partial.crdownload").toFile().createNewFile();

        DownloadWaiter waiter = new DownloadWaiter(dir, Duration.ofMillis(200));
        assertThrows(RuntimeException.class, () -> waiter.waitForPdf("cd.pdf"));
    }

    @Test
    void throwsOnTimeout(@TempDir Path dir) {
        DownloadWaiter waiter = new DownloadWaiter(dir, Duration.ofMillis(300));
        assertThrows(RuntimeException.class, () -> waiter.waitForPdf("cd.pdf"));
    }
}
