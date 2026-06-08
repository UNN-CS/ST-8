package com.mycompany.app;

import java.io.IOException;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class App {

    private static final String HOST_PLAIN = "http://www.papercdcase.com";
    private static final String HOST_SECURE = "https://www.papercdcase.com";
    private static final Path DATA_PATH = Paths.get("data", "data.txt");
    private static final Path RESULT_DIR = Paths.get("result");
    private static final Path PDF_OUTPUT = RESULT_DIR.resolve("cd.pdf");

    public static void main(String[] args) {
        System.setProperty("webdriver.chrome.driver", "C:\\WebDrivers\\chromedriver.exe");
        WebDriver browser = null;
        try {
            AlbumPayload payload = AlbumPayload.parse(DATA_PATH);
            Files.createDirectories(RESULT_DIR);
            browser = BrowserSession.open();
            SiteOpener.go(browser);
            FormActions.enterAlbumData(browser, payload);
            FormActions.pickCaseOptions(browser);
            Files.deleteIfExists(PDF_OUTPUT);
            FormActions.triggerGeneration(browser);
            PdfHandler.store(browser);
            System.out.printf("PDF saved: %s%n", PDF_OUTPUT.toAbsolutePath());
        } catch (Exception failure) {
            System.err.printf("Failed: %s%n", failure);
        } finally {
            if (browser != null) {
                browser.quit();
            }
        }
    }

    static final class DomTools {

        private DomTools() { }

        static WebElement resolve(WebDriver driver, By... candidates) {
            WebDriverWait waiter = new WebDriverWait(driver, Duration.ofSeconds(10));
            for (By candidate : candidates) {
                try {
                    return waiter.until(ExpectedConditions.presenceOfElementLocated(candidate));
                } catch (Exception ignored) { }
            }
            throw new NoSuchElementException("Element not found among provided selectors");
        }

        static void writeText(WebElement field, String value) {
            field.clear();
            field.sendKeys(value);
        }

        static void press(WebDriver driver, WebElement target) {
            try {
                target.click();
            } catch (ElementClickInterceptedException blocked) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", target);
            }
        }

        static void ensureChecked(WebDriver driver, WebElement toggle) {
            if (!toggle.isSelected()) {
                press(driver, toggle);
            }
        }
    }

    static final class BrowserSession {

        private BrowserSession() { }

        static WebDriver open() {
            return new ChromeDriver(buildOptions());
        }

        private static ChromeOptions buildOptions() {
            Map<String, Object> prefs = new HashMap<>();
            prefs.put("download.default_directory", RESULT_DIR.toAbsolutePath().toString());
            prefs.put("download.prompt_for_download", false);
            prefs.put("download.directory_upgrade", true);
            prefs.put("profile.default_content_setting_values.automatic_downloads", 1);
            prefs.put("plugins.always_open_pdf_externally", true);
            prefs.put("safebrowsing.enabled", true);

            ChromeOptions opts = new ChromeOptions();
            opts.setAcceptInsecureCerts(true);
            opts.setExperimentalOption("prefs", prefs);
            return opts;
        }
    }

    static final class SiteOpener {

        private SiteOpener() { }

        static void go(WebDriver driver) {
            try {
                driver.get(HOST_PLAIN);
            } catch (Exception primaryFailed) {
                driver.get(HOST_SECURE);
            }
        }
    }

    static final class FormActions {

        private FormActions() { }

        static void enterAlbumData(WebDriver driver, AlbumPayload payload) {
            DomTools.writeText(DomTools.resolve(driver,
                By.name("artist"),
                By.id("artist"),
                By.cssSelector("input[name*='artist' i]"),
                By.xpath("//td[contains(., 'Artist')]/following::input[1]"),
                By.xpath("//input[1]")), payload.performer());

            DomTools.writeText(DomTools.resolve(driver,
                By.name("title"),
                By.id("title"),
                By.cssSelector("input[name*='title' i]"),
                By.xpath("//td[contains(., 'Title')]/following::input[1]"),
                By.xpath("//input[2]")), payload.albumName());

            List<String> items = payload.songTitles();
            for (int idx = 0; idx < items.size(); idx++) {
                int trackNum = idx + 1;
                DomTools.writeText(DomTools.resolve(driver, trackSelectors(trackNum)), items.get(idx));
            }
        }

        static void pickCaseOptions(WebDriver driver) {
            DomTools.ensureChecked(driver, DomTools.resolve(driver,
                By.cssSelector("input[value='jewel']"),
                By.cssSelector("input[value='Jewel']"),
                By.xpath("//input[contains(translate(@value,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'jewel')]"),
                By.xpath("//label[contains(., 'Jewel')]/input"),
                By.xpath("//input[contains(following-sibling::text(), 'Jewel')]")));

            DomTools.ensureChecked(driver, DomTools.resolve(driver,
                By.cssSelector("input[value='a4']"),
                By.cssSelector("input[value='A4']"),
                By.xpath("//input[contains(translate(@value,'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'A4')]"),
                By.xpath("//label[contains(., 'A4')]/input")));

            try {
                DomTools.ensureChecked(driver, DomTools.resolve(driver,
                    By.cssSelector("input[name*='save' i]"),
                    By.cssSelector("input[name*='force' i]"),
                    By.xpath("//input[contains(., 'Force')]"),
                    By.xpath("//input[contains(translate(@name,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'force')]"),
                    By.xpath("//input[contains(@name, 'save')]")));
            } catch (NoSuchElementException missing) { }
        }

        static void triggerGeneration(WebDriver driver) {
            WebElement submitControl = DomTools.resolve(driver,
                By.cssSelector("input[type='submit']"),
                By.cssSelector("button[type='submit']"),
                By.xpath("//input[contains(translate(@value,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'create')]"),
                By.xpath("//input[contains(translate(@value,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'generate')]"),
                By.xpath("//button[contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'create')]"));
            DomTools.press(driver, submitControl);
        }

        private static By[] trackSelectors(int n) {
            return new By[] {
                By.name("track" + n),
                By.name("track_" + n),
                By.name("tracks" + n),
                By.id("track" + n),
                By.xpath("//input[@name='track[]'][" + n + "]"),
                By.xpath("//td[contains(., '" + n + "')]/following::input[1]"),
                By.xpath("//input[" + (n + 2) + "]")
            };
        }
    }

    static final class PdfHandler {

        private PdfHandler() { }

        static void store(WebDriver driver) throws IOException, InterruptedException {
            Path acquired = pollDirectory(RESULT_DIR, Duration.ofSeconds(30));
            if (acquired != null && !acquired.equals(PDF_OUTPUT)) {
                Files.move(acquired, PDF_OUTPUT, StandardCopyOption.REPLACE_EXISTING);
                return;
            }
            if (acquired != null) {
                return;
            }
            if (pullFromLinks(driver)) {
                return;
            }
            throw new IOException("PDF was not downloaded or found at generated URL");
        }

        private static Path pollDirectory(Path folder, Duration limit)
                throws IOException, InterruptedException {
            long deadline = System.currentTimeMillis() + limit.toMillis();
            while (System.currentTimeMillis() < deadline) {
                Path match = firstPdf(folder);
                if (match != null) {
                    return match;
                }
                Thread.sleep(500);
            }
            return null;
        }

        private static Path firstPdf(Path folder) throws IOException {
            if (!Files.isDirectory(folder)) {
                return null;
            }
            try (DirectoryStream<Path> entries = Files.newDirectoryStream(folder, "*.pdf")) {
                for (Path file : entries) {
                    if (!file.getFileName().toString().endsWith(".crdownload")) {
                        return file;
                    }
                }
            }
            return null;
        }

        private static boolean pullFromLinks(WebDriver driver) throws IOException {
            List<String> candidates = new ArrayList<>();
            candidates.add(driver.getCurrentUrl());
            for (WebElement anchor : driver.findElements(By.tagName("a"))) {
                String link = anchor.getAttribute("href");
                if (link != null && !link.isEmpty()) {
                    candidates.add(link);
                }
            }
            for (String candidate : candidates) {
                if (candidate == null || candidate.startsWith("data:")) {
                    continue;
                }
                if (fetchRemote(candidate)) {
                    return true;
                }
            }
            return false;
        }

        private static boolean fetchRemote(String address) throws IOException {
            URLConnection conn = new URL(address).openConnection();
            conn.setConnectTimeout(10_000);
            conn.setReadTimeout(10_000);
            String mime = conn.getContentType();
            String lowered = address.toLowerCase();
            boolean pdfLike = lowered.contains(".pdf")
                || lowered.contains("pdf")
                || (mime != null && mime.toLowerCase().contains("pdf"));
            if (!pdfLike) {
                return false;
            }
            Files.copy(conn.getInputStream(), PDF_OUTPUT, StandardCopyOption.REPLACE_EXISTING);
            return Files.exists(PDF_OUTPUT) && Files.size(PDF_OUTPUT) > 0;
        }
    }

    record AlbumPayload(String performer, String albumName, List<String> songTitles) {

        private static final int TRACK_LIMIT = 18;

        static AlbumPayload parse(Path file) throws IOException {
            List<String> raw = Files.readAllLines(file, StandardCharsets.UTF_8);
            String performer = "";
            String albumName = "";
            List<String> songTitles = new ArrayList<>();
            boolean readingTracks = false;

            for (String row : raw) {
                String trimmed = row.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                if (trimmed.startsWith("Artist:")) {
                    performer = trimmed.substring("Artist:".length()).trim();
                    readingTracks = false;
                } else if (trimmed.startsWith("Title:")) {
                    albumName = trimmed.substring("Title:".length()).trim();
                    readingTracks = false;
                } else if (trimmed.equals("Tracks:")) {
                    readingTracks = true;
                } else if (readingTracks && songTitles.size() < TRACK_LIMIT) {
                    songTitles.add(trimmed.replaceFirst("^\\d+\\.\\s*", ""));
                }
            }
            return new AlbumPayload(performer, albumName, songTitles);
        }
    }
}
