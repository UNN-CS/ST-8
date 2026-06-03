package com.mycompany.app;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Stream;

final class DownloadWatcher {
    private final Path directory;

    DownloadWatcher(Path directory) {
        this.directory = directory;
    }

    Path waitForPdf(int timeoutSeconds) throws IOException, InterruptedException {
        Instant deadline = Instant.now().plusSeconds(timeoutSeconds);
        while (Instant.now().isBefore(deadline)) {
            Optional<Path> pdf = newestCompletedPdf();
            if (pdf.isPresent()) {
                return pdf.get();
            }
            Thread.sleep(Duration.ofMillis(500).toMillis());
        }
        throw new IOException("PDF was not downloaded in " + timeoutSeconds + " seconds");
    }

    void storeAs(Path downloaded, Path target) throws IOException {
        if (downloaded.toAbsolutePath().equals(target.toAbsolutePath())) {
            return;
        }
        Files.move(downloaded, target, StandardCopyOption.REPLACE_EXISTING);
    }

    private Optional<Path> newestCompletedPdf() throws IOException {
        try (Stream<Path> files = Files.list(directory)) {
            return files
                    .filter(Files::isRegularFile)
                    .filter(DownloadWatcher::isPdf)
                    .filter(path -> !path.getFileName().toString().endsWith(".crdownload"))
                    .max(Comparator.comparingLong(DownloadWatcher::lastModifiedMillis));
        }
    }

    private static boolean isPdf(Path path) {
        return path.getFileName().toString().toLowerCase().endsWith(".pdf");
    }

    private static long lastModifiedMillis(Path path) {
        try {
            return Files.getLastModifiedTime(path).toMillis();
        } catch (IOException ex) {
            return 0L;
        }
    }
}
