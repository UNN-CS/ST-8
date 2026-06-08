import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class CdCaseGenerator {

    private final DownloadWaiter downloadWaiter;

    public CdCaseGenerator(DownloadWaiter downloadWaiter) {
        this.downloadWaiter = downloadWaiter;
    }

    public Path generate(CdCaseData data, Path resultDir) throws IOException {
        Files.createDirectories(resultDir);
        String downloadPath = resultDir.toAbsolutePath().toString();

        WebDriver driver = new ChromeDriver(createChromeOptions(downloadPath));
        try {
            driver.get(AppConfig.SITE_URL);

            WebDriverWait wait = new WebDriverWait(driver, AppConfig.FORM_LOAD_TIMEOUT);
            PaperCdCasePage page = new PaperCdCasePage(driver, wait);

            page.waitForForm();
            page.setArtist(data.getArtist());
            page.setTitle(data.getTitle());

            for (int i = 0; i < data.getTracks().size(); i++) {
                page.setTrack(i + 1, data.getTracks().get(i));
            }

            page.selectPaperSizeA4();
            page.selectJewelCase();
            page.enableForceSaveAs();
            page.submit();

            downloadWaiter.waitForPdf(resultDir, AppConfig.DOWNLOAD_TIMEOUT, AppConfig.DOWNLOAD_POLL_INTERVAL);
            return downloadWaiter.renameToOutput(resultDir, AppConfig.OUTPUT_PDF_NAME);
        } finally {
            driver.quit();
        }
    }

    private ChromeOptions createChromeOptions(String downloadDir) {
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", downloadDir);
        prefs.put("download.prompt_for_download", false);
        prefs.put("plugins.always_open_pdf_externally", true);

        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("prefs", prefs);
        options.addArguments("--ignore-certificate-errors");
        return options;
    }
}
