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

    private static final String PAPER_CD_HTTP  = "http://www.papercdcase.com";
    private static final String PAPER_CD_HTTPS = "https://www.papercdcase.com";
    private static final Path   SOURCE_TXT     = Paths.get("data", "data.txt");
    private static final Path   SAVE_FOLDER    = Paths.get("result");
    private static final Path   TARGET_PDF     = SAVE_FOLDER.resolve("cd.pdf");

    public static void main(String[] args) {
        System.setProperty("webdriver.chrome.driver",
            "C:\\WebDrivers\\chromedriver.exe");

        WebDriver session = null;
        try {
            DiscMetadata metadata = DiscMetadata.load(SOURCE_TXT);
            Files.createDirectories(SAVE_FOLDER);

            session = ChromeLauncher.start();
            WebSiteAccess.navigate(session);
            CoverFormWorker.fillFields(session, metadata);
            CoverFormWorker.applySettings(session);

            Files.deleteIfExists(TARGET_PDF);
            CoverFormWorker.submitForm(session);
            ResultSaver.persist(session);

            System.out.printf("PDF saved: %s%n",
                TARGET_PDF.toAbsolutePath());
        } catch (Exception e) {
            System.err.printf("Failed: %s%n", e);
        } finally {
            if (session != null) {
                session.quit();
            }
        }
    }

    static final class UiInteraction {

        private UiInteraction() { }

        static WebElement findFirst(WebDriver drv, By... locators) {
            WebDriverWait wait = new WebDriverWait(drv, Duration.ofSeconds(10));
            for (By locator : locators) {
                try {
                    return wait.until(
                        ExpectedConditions.presenceOfElementLocated(locator));
                } catch (Exception ex) {
                    // try next locator
                }
            }
            throw new NoSuchElementException(
                "None of the fallback selectors matched");
        }

        static void typeInto(WebElement input, String text) {
            input.clear();
            input.sendKeys(text);
        }

        static void clickSafely(WebDriver drv, WebElement node) {
            try {
                node.click();
            } catch (ElementClickInterceptedException ex) {
                ((JavascriptExecutor) drv).executeScript(
                    "arguments[0].click();", node);
            }
        }

        static void selectRadio(WebDriver drv, WebElement option) {
            if (!option.isSelected()) {
                clickSafely(drv, option);
            }
        }
    }

    static final class ChromeLauncher {

        private ChromeLauncher() { }

        static WebDriver start() {
            return new ChromeDriver(prepareChromeSettings());
        }

        private static ChromeOptions prepareChromeSettings() {
            Map<String, Object> downloadPrefs = new HashMap<>();
            downloadPrefs.put("download.default_directory",
                SAVE_FOLDER.toAbsolutePath().toString());
            downloadPrefs.put("download.prompt_for_download", false);
            downloadPrefs.put("download.directory_upgrade", true);
            downloadPrefs.put(
                "profile.default_content_setting_values.automatic_downloads", 1);
            downloadPrefs.put("plugins.always_open_pdf_externally", true);
            downloadPrefs.put("safebrowsing.enabled", true);

            ChromeOptions settings = new ChromeOptions();
            settings.setAcceptInsecureCerts(true);
            settings.setExperimentalOption("prefs", downloadPrefs);
            return settings;
        }
    }

    static final class WebSiteAccess {

        private WebSiteAccess() { }

        static void navigate(WebDriver drv) {
            try {
                drv.get(PAPER_CD_HTTP);
            } catch (Exception ex) {
                drv.get(PAPER_CD_HTTPS);
            }
        }
    }

    static final class CoverFormWorker {

        private CoverFormWorker() { }

        static void fillFields(WebDriver drv, DiscMetadata meta) {
            UiInteraction.typeInto(UiInteraction.findFirst(drv,
                By.name("artist"),
                By.id("artist"),
                By.cssSelector("input[name*='artist' i]"),
                By.xpath("//td[contains(., 'Artist')]/following::input[1]"),
                By.xpath("//input[1]")), meta.artist());

            UiInteraction.typeInto(UiInteraction.findFirst(drv,
                By.name("title"),
                By.id("title"),
                By.cssSelector("input[name*='title' i]"),
                By.xpath("//td[contains(., 'Title')]/following::input[1]"),
                By.xpath("//input[2]")), meta.title());

            List<String> songs = meta.tracks();
            for (int i = 0; i < songs.size(); i++) {
                UiInteraction.typeInto(
                    UiInteraction.findFirst(drv, buildTrackLocators(i + 1)),
                    songs.get(i));
            }
        }

        static void applySettings(WebDriver drv) {
            UiInteraction.selectRadio(drv, UiInteraction.findFirst(drv,
                By.cssSelector("input[value='jewel']"),
                By.cssSelector("input[value='Jewel']"),
                By.xpath("//input[contains(translate(@value,"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),"
                    + "'jewel')]"),
                By.xpath("//label[contains(., 'Jewel')]/input"),
                By.xpath("//input[contains(following-sibling::text(), 'Jewel')]")));

            UiInteraction.selectRadio(drv, UiInteraction.findFirst(drv,
                By.cssSelector("input[value='a4']"),
                By.cssSelector("input[value='A4']"),
                By.xpath("//input[contains(translate(@value,"
                    + "'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),"
                    + "'A4')]"),
                By.xpath("//label[contains(., 'A4')]/input")));

            try {
                UiInteraction.selectRadio(drv, UiInteraction.findFirst(drv,
                    By.cssSelector("input[name*='save' i]"),
                    By.cssSelector("input[name*='force' i]"),
                    By.xpath("//input[contains(., 'Force')]"),
                    By.xpath("//input[contains(translate(@name,"
                        + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),"
                        + "'force')]"),
                    By.xpath("//input[contains(@name, 'save')]")));
            } catch (NoSuchElementException ex) {
                // optional checkbox — skip if absent
            }
        }

        static void submitForm(WebDriver drv) {
            WebElement actionBtn = UiInteraction.findFirst(drv,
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
            UiInteraction.clickSafely(drv, actionBtn);
        }

        private static By[] buildTrackLocators(int number) {
            return new By[] {
                By.name("track" + number),
                By.name("track_" + number),
                By.name("tracks" + number),
                By.id("track" + number),
                By.xpath("//input[@name='track[]'][" + number + "]"),
                By.xpath("//td[contains(., '" + number + "')]/following::input[1]"),
                By.xpath("//input[" + (number + 2) + "]")
            };
        }
    }

    static final class ResultSaver {

        private ResultSaver() { }

        static void persist(WebDriver drv)
                throws IOException, InterruptedException {
            Path downloaded = waitForFile(SAVE_FOLDER, Duration.ofSeconds(30));

            if (downloaded != null && !downloaded.equals(TARGET_PDF)) {
                Files.move(downloaded, TARGET_PDF, StandardCopyOption.REPLACE_EXISTING);
                return;
            }
            if (downloaded != null) {
                return;
            }
            if (extractFromPage(drv)) {
                return;
            }
            throw new IOException(
                "PDF was not downloaded or found at generated URL");
        }

        private static Path waitForFile(Path dir, Duration timeout)
                throws IOException, InterruptedException {
            long until = System.currentTimeMillis() + timeout.toMillis();
            while (System.currentTimeMillis() < until) {
                Path pdf = locatePdf(dir);
                if (pdf != null) {
                    return pdf;
                }
                Thread.sleep(500);
            }
            return null;
        }

        private static Path locatePdf(Path dir) throws IOException {
            if (!Files.isDirectory(dir)) {
                return null;
            }
            try (DirectoryStream<Path> stream =
                    Files.newDirectoryStream(dir, "*.pdf")) {
                for (Path entry : stream) {
                    if (!entry.getFileName().toString().endsWith(".crdownload")) {
                        return entry;
                    }
                }
            }
            return null;
        }

        private static boolean extractFromPage(WebDriver drv) throws IOException {
            List<String> urls = new ArrayList<>();
            urls.add(drv.getCurrentUrl());

            for (WebElement link : drv.findElements(By.tagName("a"))) {
                String href = link.getAttribute("href");
                if (href != null && !href.isEmpty()) {
                    urls.add(href);
                }
            }

            for (String url : urls) {
                if (url == null || url.startsWith("data:")) {
                    continue;
                }
                if (downloadFromUrl(url)) {
                    return true;
                }
            }
            return false;
        }

        private static boolean downloadFromUrl(String url) throws IOException {
            URLConnection connection = new URL(url).openConnection();
            connection.setConnectTimeout(10_000);
            connection.setReadTimeout(10_000);

            String contentType = connection.getContentType();
            String urlLower = url.toLowerCase();
            boolean looksLikePdf = urlLower.contains(".pdf")
                || urlLower.contains("pdf")
                || (contentType != null && contentType.toLowerCase().contains("pdf"));

            if (!looksLikePdf) {
                return false;
            }

            Files.copy(connection.getInputStream(), TARGET_PDF,
                StandardCopyOption.REPLACE_EXISTING);
            return Files.exists(TARGET_PDF) && Files.size(TARGET_PDF) > 0;
        }
    }

    record DiscMetadata(String artist, String title, List<String> tracks) {

        private static final int MAX_TRACKS = 18;

        static DiscMetadata load(Path path) throws IOException {
            List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
            String artistName = "";
            String albumTitle = "";
            List<String> songList = new ArrayList<>();
            boolean inTrackSection = false;

            for (String line : lines) {
                String value = line.trim();
                if (value.isEmpty()) {
                    continue;
                }
                if (value.startsWith("Artist:")) {
                    artistName = value.substring("Artist:".length()).trim();
                    inTrackSection = false;
                } else if (value.startsWith("Title:")) {
                    albumTitle = value.substring("Title:".length()).trim();
                    inTrackSection = false;
                } else if (value.equals("Tracks:")) {
                    inTrackSection = true;
                } else if (inTrackSection && songList.size() < MAX_TRACKS) {
                    songList.add(value.replaceFirst("^\\d+\\.\\s*", ""));
                }
            }
            return new DiscMetadata(artistName, albumTitle, songList);
        }
    }
}
