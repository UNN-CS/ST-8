package unn.cs.st8;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class CdCaseForm {

    private static final String SITE = "http://papercdcase.com/";

    private static final By XPATH_ARTIST = By.xpath("//input[@name='artist']");
    private static final By XPATH_TITLE = By.xpath("//input[@name='title']");
    private static final By XPATH_JEWEL = By.xpath("//input[@name='template'][@value='jewel']");
    private static final By XPATH_A4 = By.xpath("//input[@name='size'][@value='a4']");
    private static final By XPATH_FORCE_SAVE = By.xpath("//input[@name='force_saveas']");
    private static final By XPATH_SUBMIT = By.xpath("//input[@name='submit']");

    public static ChromeOptions buildChromeOptions(Path saveFolder) {
        ChromeOptions chromeOptions = new ChromeOptions();
        chromeOptions.addArguments("--ignore-certificate-errors", "--ignore-ssl-errors");

        Map<String, Object> downloadSettings = new HashMap<>();
        downloadSettings.put("download.default_directory", saveFolder.toString());
        downloadSettings.put("download.prompt_for_download", false);
        downloadSettings.put("plugins.always_open_pdf_externally", true);
        chromeOptions.setExperimentalOption("prefs", downloadSettings);

        return chromeOptions;
    }

    public static void fillAndSubmit(WebDriver driver, DataReader.AlbumData album) {
        driver.get(SITE);

        WebDriverWait waiter = new WebDriverWait(driver, Duration.ofSeconds(25));
        waiter.until(ExpectedConditions.visibilityOfElementLocated(XPATH_ARTIST));

        driver.findElement(XPATH_ARTIST).sendKeys(album.performer);
        driver.findElement(XPATH_TITLE).sendKeys(album.albumName);

        int maxTracks = Math.min(album.songList.size(), 16);
        for (int n = 1; n <= maxTracks; n++) {
            String xpath = "//input[@name='track" + n + "']";
            driver.findElement(By.xpath(xpath)).sendKeys(album.songList.get(n - 1));
        }

        driver.findElement(XPATH_JEWEL).click();
        driver.findElement(XPATH_A4).click();
        driver.findElement(XPATH_FORCE_SAVE).click();

        WebElement btn = driver.findElement(XPATH_SUBMIT);
        btn.submit();
    }

    public static void savePdfTo(Path downloadDir, Path targetFile) throws IOException, InterruptedException {
        Path source = waitForNewPdf(downloadDir, 45);
        Files.copy(source, targetFile, StandardCopyOption.REPLACE_EXISTING);
        Files.deleteIfExists(source);
    }

    private static Path waitForNewPdf(Path folder, int seconds) throws InterruptedException, IOException {
        for (int attempt = 0; attempt < seconds * 2; attempt++) {
            if (Files.isDirectory(folder)) {
                for (Path entry : Files.newDirectoryStream(folder)) {
                    String name = entry.getFileName().toString().toLowerCase();
                    if (name.endsWith(".pdf") && !name.endsWith(".crdownload")) {
                        Thread.sleep(300);
                        return entry;
                    }
                }
            }
            Thread.sleep(500);
        }
        throw new IOException("Не дождались скачивания PDF в " + folder);
    }
}
