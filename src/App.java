import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class App {
    private static final String BASE_URL = "http://www.papercdcase.com";
    private static final Path DATA_PATH = Paths.get("data", "data.txt");
    private static final Path RESULT_PATH = Paths.get("result", "cd.pdf");

    public static void main(String[] args) throws Exception {
        CoverData coverData = loadCoverData(DATA_PATH);

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--ignore-certificate-errors");
        options.addArguments("--allow-running-insecure-content");

        WebDriver driver = new ChromeDriver(options);
        try {
            driver.get(BASE_URL);

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("artist")));

            WebElement artistInput = driver.findElement(By.name("artist"));
            WebElement titleInput = driver.findElement(By.name("title"));

            artistInput.sendKeys(coverData.artist());
            titleInput.sendKeys(coverData.album());
            fillTracks(driver, coverData.tracks());

            WebElement a4Radio = driver.findElement(By.cssSelector("input[name='size'][value='a4']"));
            WebElement jewelCaseRadio = driver.findElement(By.cssSelector("input[name='template'][value='jewel']"));
            jewelCaseRadio.click();
            a4Radio.click();

            WebElement generateButton = driver.findElement(By.cssSelector("input[name='submit']"));
            generateButton.submit();

            String pdfUrl = waitForPdfUrlOrLink(driver);
            downloadPdf(pdfUrl, RESULT_PATH);
        } finally {
            driver.quit();
        }
    }

    private static String waitForPdfUrlOrLink(WebDriver driver) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        return wait.until((ExpectedCondition<String>) d -> {
            if (d == null) {
                return null;
            }

            String currentUrl = d.getCurrentUrl();
            if (currentUrl != null && currentUrl.toLowerCase().contains(".pdf")) {
                return currentUrl;
            }

            List<WebElement> links = d.findElements(By.cssSelector("a[href$='.pdf'], a[href*='.pdf']"));
            if (!links.isEmpty()) {
                return links.get(0).getAttribute("href");
            }

            return null;
        });
    }

    private static void fillTracks(WebDriver driver, List<String> tracks) {
        int limit = Math.min(18, tracks.size());
        for (int i = 0; i < limit; i++) {
            int trackIndex = i + 1;
            List<WebElement> trackInputs = driver.findElements(By.name("track" + trackIndex));
            if (!trackInputs.isEmpty()) {
                trackInputs.get(0).sendKeys(tracks.get(i));
            }
        }
    }

    private static void downloadPdf(String pdfUrl, Path targetPath) throws IOException {
        Files.createDirectories(targetPath.getParent());
        URL url = URI.create(pdfUrl).toURL();
        try (InputStream inputStream = url.openStream()) {
            Files.copy(inputStream, targetPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static CoverData loadCoverData(Path dataPath) throws IOException {
        List<String> lines = Files.readAllLines(dataPath, StandardCharsets.UTF_8);
        List<String> nonEmpty = lines.stream()
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .toList();

        if (nonEmpty.size() < 3) {
            throw new IllegalArgumentException("data.txt must contain artist, album and at least one track.");
        }

        String artist = nonEmpty.get(0);
        String album = nonEmpty.get(1);
        List<String> tracks = new ArrayList<>(nonEmpty.subList(2, nonEmpty.size()));

        if (tracks.size() > 18) {
            throw new IllegalArgumentException("No more than 18 tracks are allowed.");
        }

        return new CoverData(artist, album, tracks);
    }

    private record CoverData(String artist, String album, List<String> tracks) {
    }
}
