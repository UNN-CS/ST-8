package com.mycompany.app;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class App {
    private static final String PAGE_URL = "http://www.papercdcase.com";
    private static final Path DATA_FILE = Path.of("data", "data.txt");
    private static final Path RESULT_DIR = Path.of("result");
    private static final Path SITE_PDF_NAME = RESULT_DIR.resolve("papercdcase.pdf");
    private static final Path TARGET_PDF_NAME = RESULT_DIR.resolve("cd.pdf");
    private static final int TRACK_LIMIT = 18;

    public static void main(String[] args) {
        try {
            CdCover cover = CdCover.read(DATA_FILE);
            Files.createDirectories(RESULT_DIR);
            Files.deleteIfExists(SITE_PDF_NAME);
            Files.deleteIfExists(TARGET_PDF_NAME);

            WebDriver driver = new ChromeDriver(chromeOptions());
            try {
                fillFormAndGeneratePdf(driver, cover);
                waitForPdf();
            } finally {
                driver.quit();
            }
        } catch (IOException error) {
            throw new IllegalStateException("Cannot prepare CD cover data or result file", error);
        }
    }

    private static ChromeOptions chromeOptions() {
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", RESULT_DIR.toAbsolutePath().toString());
        prefs.put("download.prompt_for_download", false);
        prefs.put("plugins.always_open_pdf_externally", true);

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--ignore-certificate-errors");
        options.setExperimentalOption("prefs", prefs);
        return options;
    }

    private static void fillFormAndGeneratePdf(WebDriver driver, CdCover cover) {
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.get(PAGE_URL);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("artist")));

        type(driver, "artist", cover.artist);
        type(driver, "title", cover.title);

        for (int index = 0; index < cover.tracks.size(); index++) {
            type(driver, "track" + (index + 1), cover.tracks.get(index));
        }

        choose(driver, "template", "jewel");
        choose(driver, "size", "a4");
        choose(driver, "force_saveas", "yes");

        driver.findElement(By.name("submit")).submit();
    }

    private static void type(WebDriver driver, String fieldName, String value) {
        WebElement field = driver.findElement(By.name(fieldName));
        field.clear();
        field.sendKeys(value);
    }

    private static void choose(WebDriver driver, String groupName, String value) {
        WebElement option = driver.findElement(
                By.cssSelector("input[name='" + groupName + "'][value='" + value + "']"));
        if (!option.isSelected()) {
            option.click();
        }
    }

    private static void waitForPdf() throws IOException {
        long deadline = System.currentTimeMillis() + Duration.ofSeconds(60).toMillis();
        while (System.currentTimeMillis() < deadline) {
            if (Files.exists(SITE_PDF_NAME)) {
                Files.move(SITE_PDF_NAME, TARGET_PDF_NAME);
                return;
            }
            sleepQuietly();
        }

        throw new IOException("PDF was not downloaded to " + SITE_PDF_NAME);
    }

    private static void sleepQuietly() {
        try {
            Thread.sleep(500);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for PDF", error);
        }
    }

    static final class CdCover {
        final String artist;
        final String title;
        final List<String> tracks;

        private CdCover(String artist, String title, List<String> tracks) {
            this.artist = artist;
            this.title = title;
            this.tracks = tracks;
        }

        static CdCover read(Path path) throws IOException {
            String artist = "";
            String title = "";
            List<String> tracks = new ArrayList<>();
            boolean readingTracks = false;

            for (String rawLine : Files.readAllLines(path)) {
                String line = rawLine.trim();
                if (line.isEmpty()) {
                    continue;
                }

                if (line.startsWith("Artist:")) {
                    artist = line.substring("Artist:".length()).trim();
                    readingTracks = false;
                } else if (line.startsWith("Title:")) {
                    title = line.substring("Title:".length()).trim();
                    readingTracks = false;
                } else if (line.equals("Tracks:")) {
                    readingTracks = true;
                } else if (readingTracks && tracks.size() < TRACK_LIMIT) {
                    tracks.add(line);
                }
            }

            if (artist.isEmpty() || title.isEmpty() || tracks.isEmpty()) {
                throw new IOException("data.txt must contain artist, title and at least one track");
            }

            return new CdCover(artist, title, tracks);
        }
    }
}
