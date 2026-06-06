import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class CdCaseGenerator {

    private static final Duration DOWNLOAD_TIMEOUT = Duration.ofSeconds(30);

    private final Path resultDir;

    public CdCaseGenerator(Path resultDir) {
        this.resultDir = resultDir;
    }

    public Path generate(CdCaseData data) throws InterruptedException {
        resultDir.toFile().mkdirs();

        ChromeDriver driver = new ChromeDriver(buildChromeOptions());
        try {
            PaperCdCasePage page = new PaperCdCasePage(driver);
            page.open();
            page.fill(data);
            page.submit();

            return new DownloadWaiter(resultDir, DOWNLOAD_TIMEOUT).waitForPdf("cd.pdf");
        } finally {
            driver.quit();
        }
    }

    private ChromeOptions buildChromeOptions() {
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("plugins.always_open_pdf_externally", true);
        prefs.put("download.default_directory", resultDir.toFile().getAbsolutePath());
        prefs.put("download.prompt_for_download", false);
        prefs.put("download.directory_upgrade", true);

        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("prefs", prefs);
        options.setAcceptInsecureCerts(true);
        return options;
    }
}
