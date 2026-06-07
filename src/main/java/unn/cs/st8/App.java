package unn.cs.st8;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class App {

    private static final String PAGE_URL = "http://papercdcase.com/";

    public static void main(String[] args) {
        System.setProperty("webdriver.chrome.driver",
                "D:\\chrome\\chromedriver-win64\\chromedriver.exe");

        Path dataFile = Paths.get("data", "data.txt");
        Path resultFolder = Paths.get("result");
        Path outputPdf = resultFolder.resolve("cd.pdf");

        try {
            Files.createDirectories(resultFolder);
            DataReader.AlbumData album = DataReader.read(dataFile);

            WebDriver webDriver = new ChromeDriver(createChromeOptions(resultFolder.toAbsolutePath()));
            try {
                webDriver.get(PAGE_URL);

                WebDriverWait wait = new WebDriverWait(webDriver, Duration.ofSeconds(25));
                wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//input[@name='artist']")));

                webDriver.findElement(By.xpath("//input[@name='artist']"))
                        .sendKeys(album.performer);
                webDriver.findElement(By.xpath("//input[@name='title']"))
                        .sendKeys(album.albumName);

                int trackCount = Math.min(album.songList.size(), 16);
                for (int i = 1; i <= trackCount; i++) {
                    webDriver.findElement(By.xpath("//input[@name='track" + i + "']"))
                            .sendKeys(album.songList.get(i - 1));
                }

                webDriver.findElement(By.xpath("//input[@name='template'][@value='jewel']")).click();
                webDriver.findElement(By.xpath("//input[@name='size'][@value='a4']")).click();
                webDriver.findElement(By.xpath("//input[@name='force_saveas']")).click();

                WebElement btn = webDriver.findElement(By.xpath("//input[@name='submit']"));
                btn.submit();

                saveDownloadedPdf(resultFolder.toAbsolutePath(), outputPdf.toAbsolutePath());
                System.out.println("Обложка сохранена: " + outputPdf.toAbsolutePath());
            } finally {
                webDriver.quit();
            }
        } catch (Exception e) {
            System.out.println("Error");
            System.out.println(e.toString());
        }
    }

    private static ChromeOptions createChromeOptions(Path saveFolder) {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--ignore-certificate-errors", "--ignore-ssl-errors");

        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", saveFolder.toString());
        prefs.put("download.prompt_for_download", false);
        prefs.put("plugins.always_open_pdf_externally", true);
        options.setExperimentalOption("prefs", prefs);

        return options;
    }

    private static void saveDownloadedPdf(Path downloadDir, Path targetFile)
            throws IOException, InterruptedException {
        Path source = waitForNewPdf(downloadDir, targetFile.getFileName().toString(), 90);
        Files.copy(source, targetFile, StandardCopyOption.REPLACE_EXISTING);
        if (!source.equals(targetFile)) {
            Files.deleteIfExists(source);
        }
    }

    private static Path waitForNewPdf(Path folder, String skipFileName, int seconds)
            throws InterruptedException, IOException {
        for (int attempt = 0; attempt < seconds * 2; attempt++) {
            if (Files.isDirectory(folder)) {
                boolean downloadInProgress = false;
                Path completed = null;
                for (Path entry : Files.newDirectoryStream(folder)) {
                    String name = entry.getFileName().toString();
                    if (name.contains(".crdownload")) {
                        downloadInProgress = true;
                        break;
                    }
                    if (name.equalsIgnoreCase(skipFileName)) {
                        continue;
                    }
                    if (name.toLowerCase().endsWith(".pdf")) {
                        completed = entry;
                    }
                }
                if (!downloadInProgress && completed != null) {
                    Thread.sleep(500);
                    return completed;
                }
            }
            Thread.sleep(500);
        }
        throw new IOException("Не дождались скачивания PDF в " + folder);
    }
}
