import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.time.Instant;

public class DownloadWaiter {

    private static final long POLL_INTERVAL_MS = 500;

    private final Path downloadDir;
    private final Duration timeout;

    public DownloadWaiter(Path downloadDir, Duration timeout) {
        this.downloadDir = downloadDir;
        this.timeout = timeout;
    }

    public Path waitForPdf(String targetName) throws InterruptedException {
        Instant deadline = Instant.now().plus(timeout);

        while (Instant.now().isBefore(deadline)) {
            File[] candidates = downloadDir.toFile().listFiles(
                (dir, name) -> name.endsWith(".pdf")
                            && !name.equals(targetName)
                            && !name.endsWith(".crdownload")
            );
            if (candidates != null && candidates.length > 0) {
                Path target = downloadDir.resolve(targetName);
                try {
                    Files.move(candidates[0].toPath(), target, StandardCopyOption.REPLACE_EXISTING);
                    return target;
                } catch (Exception e) {
                    throw new RuntimeException("Failed to rename downloaded PDF", e);
                }
            }

            File existing = downloadDir.resolve(targetName).toFile();
            if (existing.exists() && existing.length() > 0) {
                return existing.toPath();
            }

            Thread.sleep(POLL_INTERVAL_MS);
        }

        throw new RuntimeException(
            "PDF not found in " + downloadDir + " within " + timeout.getSeconds() + "s"
        );
    }
}
