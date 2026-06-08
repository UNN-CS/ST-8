import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Stream;

public final class DownloadWaiter {

    public Path waitForPdf(Path downloadDir, Duration timeout, Duration pollInterval) throws IOException {
        long deadline = System.currentTimeMillis() + timeout.toMillis();

        while (System.currentTimeMillis() < deadline) {
            Optional<Path> pdf = findLatestPdf(downloadDir);
            if (pdf.isPresent()) {
                return pdf.get();
            }
            sleep(pollInterval);
        }

        throw new IOException("PDF was not downloaded within " + timeout.getSeconds() + " seconds");
    }

    public Path renameToOutput(Path downloadDir, String outputName) throws IOException {
        Path target = downloadDir.resolve(outputName);
        if (Files.exists(target)) {
            return target;
        }

        Optional<Path> pdf = findLatestPdf(downloadDir);
        if (pdf.isEmpty()) {
            throw new IOException("No PDF file found in " + downloadDir);
        }

        Files.move(pdf.get(), target);
        return target;
    }

    private Optional<Path> findLatestPdf(Path downloadDir) throws IOException {
        if (!Files.isDirectory(downloadDir)) {
            return Optional.empty();
        }

        try (Stream<Path> files = Files.list(downloadDir)) {
            return files
                    .filter(path -> {
                        String name = path.getFileName().toString().toLowerCase();
                        return name.endsWith(".pdf") && !name.endsWith(".crdownload");
                    })
                    .max(Comparator.comparingLong(this::lastModifiedSafe));
        }
    }

    private long lastModifiedSafe(Path path) {
        try {
            return Files.getLastModifiedTime(path).toMillis();
        } catch (IOException exception) {
            return 0L;
        }
    }

    private void sleep(Duration duration) throws IOException {
        try {
            Thread.sleep(duration.toMillis());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IOException("Download wait interrupted", exception);
        }
    }
}
