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

    private static final String SITE_HTTP  = "http://www.papercdcase.com";
    private static final String SITE_HTTPS = "https://www.papercdcase.com";
    private static final Path   INPUT_FILE = Paths.get("data", "data.txt");
    private static final Path   OUTPUT_DIR = Paths.get("result");
    private static final Path   OUTPUT_PDF = OUTPUT_DIR.resolve("cd.pdf");

    public static void main(String[] args) {
        System.setProperty("webdriver.chrome.driver",
            "C:\\WebDrivers\\chromedriver.exe");

        WebDriver browser = null;
        try {
            AlbumInfo album = AlbumInfo.fromFile(INPUT_FILE);
            Files.createDirectories(OUTPUT_DIR);

            browser = BrowserFactory.launch();
            SiteNavigator.open(browser);
            FormAutomation.populate(browser, album);
            FormAutomation.configureOptions(browser);

            Files.deleteIfExists(OUTPUT_PDF);
            FormAutomation.generate(browser);
            PdfCollector.collect(browser);

            System.out.printf("PDF saved: %s%n",
                OUTPUT_PDF.toAbsolutePath());
        } catch (Exception ex) {
            System.err.printf("Failed: %s%n", ex);
        } finally {
            if (browser != null) {
                browser.quit();
            }
        }
    }

    record AlbumInfo(String artist, String title, List<String> tracks) {

        static AlbumInfo fromFile(Path path) throws IOException {
            List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
            String performer = "";
            String albumName = "";
            List<String> songList = new ArrayList<>();
            boolean insideTrackBlock = false;

            for (String raw : lines) {
                String text = raw.trim();
                if (text.isEmpty()) {
                    continue;
                }
                if (text.startsWith("Artist:")) {
                    performer = text.substring("Artist:".length()).trim();
                    insideTrackBlock = false;
                } else if (text.startsWith("Title:")) {
                    albumName = text.substring("Title:".length()).trim();
                    insideTrackBlock = false;
                } else if (text.equals("Tracks:")) {
                    insideTrackBlock = true;
                } else if (insideTrackBlock && songList.size() < 18) {
                    songList.add(text.replaceFirst("^\\d+\\.\\s*", ""));
                }
            }
            return new AlbumInfo(performer, albumName, songList);
        }
    }

    static final class BrowserFactory {

        private BrowserFactory() { }

        static WebDriver launch() {
            return new ChromeDriver(buildOptions());
        }

        private static ChromeOptions buildOptions() {
            Map<String, Object> chromePrefs = new HashMap<>();
            chromePrefs.put("download.default_directory",
                OUTPUT_DIR.toAbsolutePath().toString());
            chromePrefs.put("download.prompt_for_download", false);
            chromePrefs.put("download.directory_upgrade", true);
            chromePrefs.put(
                "profile.default_content_setting_values.automatic_downloads", 1);
            chromePrefs.put("plugins.always_open_pdf_externally", true);
            chromePrefs.put("safebrowsing.enabled", true);

            ChromeOptions opts = new ChromeOptions();
            opts.setAcceptInsecureCerts(true);
            opts.setExperimentalOption("prefs", chromePrefs);
            return opts;
        }
    }

    static final class SiteNavigator {

        private SiteNavigator() { }

        static void open(WebDriver driver) {
            try {
                driver.get(SITE_HTTP);
            } catch (Exception ignored) {
                driver.get(SITE_HTTPS);
            }
        }
    }

    static final class FormAutomation {

        private FormAutomation() { }

        static void populate(WebDriver driver, AlbumInfo album) {
            ElementHelper.enterText(ElementHelper.locate(driver,
                By.name("artist"),
                By.id("artist"),
                By.cssSelector("input[name*='artist' i]"),
                By.xpath("//td[contains(., 'Artist')]/following::input[1]"),
                By.xpath("//input[1]")), album.artist());

            ElementHelper.enterText(ElementHelper.locate(driver,
                By.name("title"),
                By.id("title"),
                By.cssSelector("input[name*='title' i]"),
                By.xpath("//td[contains(., 'Title')]/following::input[1]"),
                By.xpath("//input[2]")), album.title());

            for (int idx = 0; idx < album.tracks().size(); idx++) {
                ElementHelper.enterText(
                    ElementHelper.locate(driver, trackSelectors(idx + 1)),
                    album.tracks().get(idx));
            }
        }

        static void configureOptions(WebDriver driver) {
            ElementHelper.ensureChecked(driver, ElementHelper.locate(driver,
                By.cssSelector("input[value='jewel']"),
                By.cssSelector("input[value='Jewel']"),
                By.xpath("//input[contains(translate(@value,"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),"
                    + "'jewel')]"),
                By.xpath("//label[contains(., 'Jewel')]/input"),
                By.xpath("//input[contains(following-sibling::text(), 'Jewel')]")));

            ElementHelper.ensureChecked(driver, ElementHelper.locate(driver,
                By.cssSelector("input[value='a4']"),
                By.cssSelector("input[value='A4']"),
                By.xpath("//input[contains(translate(@value,"
                    + "'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),"
                    + "'A4')]"),
                By.xpath("//label[contains(., 'A4')]/input")));

            try {
                ElementHelper.ensureChecked(driver, ElementHelper.locate(driver,
                    By.cssSelector("input[name*='save' i]"),
                    By.cssSelector("input[name*='force' i]"),
                    By.xpath("//input[contains(., 'Force')]"),
                    By.xpath("//input[contains(translate(@name,"
                        + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),"
                        + "'force')]"),
                    By.xpath("//input[contains(@name, 'save')]")));
            } catch (NoSuchElementException ignored) {
            }
        }

        static void generate(WebDriver driver) {
            WebElement submitBtn = ElementHelper.locate(driver,
                By.cssSelector("input[type='submit']"),
                By.cssSelector("button[type='submit']"),
                By.xpath("//input[contains(translate(@value,"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),"
                    + "'create')]"),
                By.xpath("//input[contains(translate(@value,"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),"
                    + "'generate')]"),
                By.xpath("//button[contains(translate(.,"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),"
                    + "'create')]"));
            ElementHelper.safeClick(driver, submitBtn);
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

    static final class ElementHelper {

        private ElementHelper() { }

        static WebElement locate(WebDriver driver, By... selectors) {
            WebDriverWait waiter = new WebDriverWait(driver, Duration.ofSeconds(10));
            for (By selector : selectors) {
                try {
                    return waiter.until(
                        ExpectedConditions.presenceOfElementLocated(selector));
                } catch (Exception ignored) {
                }
            }
            throw new NoSuchElementException(
                "None of the fallback selectors matched");
        }

        static void enterText(WebElement field, String value) {
            field.clear();
            field.sendKeys(value);
        }

        static void safeClick(WebDriver driver, WebElement target) {
            try {
                target.click();
            } catch (ElementClickInterceptedException ex) {
                ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].click();", target);
            }
        }

        static void ensureChecked(WebDriver driver, WebElement radio) {
            if (!radio.isSelected()) {
                safeClick(driver, radio);
            }
        }
    }

    static final class PdfCollector {

        private PdfCollector() { }

        static void collect(WebDriver driver)
                throws IOException, InterruptedException {
            Path saved = awaitDownload(OUTPUT_DIR, Duration.ofSeconds(30));

            if (saved != null && !saved.equals(OUTPUT_PDF)) {
                Files.move(saved, OUTPUT_PDF, StandardCopyOption.REPLACE_EXISTING);
                return;
            }
            if (saved != null) {
                return;
            }
            if (fetchFromPage(driver)) {
                return;
            }
            throw new IOException(
                "PDF was not downloaded or found at generated URL");
        }

        private static Path awaitDownload(Path folder, Duration limit)
                throws IOException, InterruptedException {
            long deadline = System.currentTimeMillis() + limit.toMillis();
            while (System.currentTimeMillis() < deadline) {
                Path found = scanForPdf(folder);
                if (found != null) {
                    return found;
                }
                Thread.sleep(500);
            }
            return null;
        }

        private static Path scanForPdf(Path folder) throws IOException {
            if (!Files.isDirectory(folder)) {
                return null;
            }
            try (DirectoryStream<Path> entries =
                    Files.newDirectoryStream(folder, "*.pdf")) {
                for (Path file : entries) {
                    if (!file.getFileName().toString().endsWith(".crdownload")) {
                        return file;
                    }
                }
            }
            return null;
        }

        private static boolean fetchFromPage(WebDriver driver) throws IOException {
            List<String> candidates = new ArrayList<>();
            candidates.add(driver.getCurrentUrl());

            for (WebElement anchor : driver.findElements(By.tagName("a"))) {
                String href = anchor.getAttribute("href");
                if (href != null && !href.isEmpty()) {
                    candidates.add(href);
                }
            }

            for (String link : candidates) {
                if (link == null || link.startsWith("data:")) {
                    continue;
                }
                if (pullPdfFromUrl(link)) {
                    return true;
                }
            }
            return false;
        }

        private static boolean pullPdfFromUrl(String url) throws IOException {
            URLConnection conn = new URL(url).openConnection();
            conn.setConnectTimeout(10_000);
            conn.setReadTimeout(10_000);

            String mime = conn.getContentType();
            String lower = url.toLowerCase();
            boolean isPdf = lower.contains(".pdf")
                || lower.contains("pdf")
                || (mime != null && mime.toLowerCase().contains("pdf"));

            if (!isPdf) {
                return false;
            }

            Files.copy(conn.getInputStream(), OUTPUT_PDF,
                StandardCopyOption.REPLACE_EXISTING);
            return Files.exists(OUTPUT_PDF) && Files.size(OUTPUT_PDF) > 0;
        }
    }
}
