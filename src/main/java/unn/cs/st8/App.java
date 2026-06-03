package unn.cs.st8;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class App {
    private static final String CHROME_DRIVER_PATH =
            "D:\\chrome\\chromedriver-win64\\chromedriver.exe";
    private static final String PAGE_URL = "http://www.papercdcase.com/";
    private static final Path DATA_FILE = Paths.get("data", "data.txt");
    private static final Path RESULT_DIR = Paths.get("result");
    private static final Path OUTPUT_PDF = RESULT_DIR.resolve("cd.pdf");

    public static void main(String[] args) {
        String driverPath = System.getenv("CHROME_DRIVER_PATH");
        if (driverPath == null || driverPath.isBlank()) {
            driverPath = CHROME_DRIVER_PATH;
        }
        System.setProperty("webdriver.chrome.driver", driverPath);

        Path resultAbsolute = RESULT_DIR.toAbsolutePath();
        try {
            Files.createDirectories(resultAbsolute);
        } catch (IOException e) {
            throw new RuntimeException("Cannot create result directory", e);
        }

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--ignore-certificate-errors");
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", resultAbsolute.toString());
        prefs.put("download.prompt_for_download", false);
        prefs.put("download.directory_upgrade", true);
        prefs.put("plugins.always_open_pdf_externally", true);
        prefs.put("safebrowsing.enabled", true);
        options.setExperimentalOption("prefs", prefs);

        WebDriver webDriver = new ChromeDriver(options);
        try {
            run(webDriver, resultAbsolute);
        } catch (Exception e) {
            System.out.println("Error");
            System.out.println(e.toString());
        } finally {
            webDriver.quit();
        }
    }

    private static void run(WebDriver webDriver, Path downloadDir) throws IOException, InterruptedException {
        CoverData data = CoverData.load(DATA_FILE);

        webDriver.get(PAGE_URL);
        WebDriverWait wait = new WebDriverWait(webDriver, Duration.ofSeconds(30));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.name("artist")));

        webDriver.findElement(By.name("artist")).sendKeys(data.artist);
        webDriver.findElement(By.name("title")).sendKeys(data.title);

        for (int i = 0; i < data.tracks.size() && i < 16; i++) {
            String trackField = "track" + (i + 1);
            webDriver.findElement(By.name(trackField)).sendKeys(data.tracks.get(i));
        }

        webDriver.findElement(By.cssSelector("input[name='template'][value='jewel']")).click();
        webDriver.findElement(By.cssSelector("input[name='size'][value='a4']")).click();
        webDriver.findElement(By.name("force_saveas")).click();

        WebElement submitButton = webDriver.findElement(By.name("submit"));
        submitButton.submit();

        Path downloaded = waitForDownloadedPdf(downloadDir, 60);
        Files.move(downloaded, OUTPUT_PDF, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("PDF saved: " + OUTPUT_PDF.toAbsolutePath());
    }

    private static Path waitForDownloadedPdf(Path downloadDir, int timeoutSeconds)
            throws InterruptedException, IOException {
        long deadline = System.currentTimeMillis() + timeoutSeconds * 1000L;
        while (System.currentTimeMillis() < deadline) {
            Optional<Path> pdf = findCompletePdf(downloadDir);
            if (pdf.isPresent()) {
                Thread.sleep(500);
                return pdf.get();
            }
            Thread.sleep(500);
        }
        throw new RuntimeException("PDF download timeout in " + downloadDir);
    }

    private static Optional<Path> findCompletePdf(Path downloadDir) throws IOException {
        if (!Files.isDirectory(downloadDir)) {
            return Optional.empty();
        }
        try (Stream<Path> files = Files.list(downloadDir)) {
            return files
                    .filter(p -> Files.isRegularFile(p))
                    .filter(p -> p.getFileName().toString().toLowerCase().endsWith(".pdf"))
                    .filter(p -> !p.getFileName().toString().endsWith(".crdownload"))
                    .filter(p -> !p.equals(OUTPUT_PDF.toAbsolutePath()))
                    .findFirst();
        }
    }

    private static final class CoverData {
        final String artist;
        final String title;
        final List<String> tracks;

        CoverData(String artist, String title, List<String> tracks) {
            this.artist = artist;
            this.title = title;
            this.tracks = tracks;
        }

        static CoverData load(Path path) throws IOException {
            List<String> lines = Files.readAllLines(path).stream()
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
            if (lines.size() < 2) {
                throw new IllegalArgumentException("data.txt must contain artist and title");
            }
            String artist = lines.get(0);
            String title = lines.get(1);
            List<String> tracks = lines.size() > 2
                    ? new ArrayList<>(lines.subList(2, lines.size()))
                    : new ArrayList<>();
            if (tracks.size() > 18) {
                throw new IllegalArgumentException("At most 18 tracks allowed in data.txt");
            }
            return new CoverData(artist, title, tracks);
        }
    }
}
