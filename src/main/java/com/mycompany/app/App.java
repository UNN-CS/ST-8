package com.mycompany.app;

import io.github.bonigarcia.wdm.WebDriverManager;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class App {
    private static final Path DATA_FILE = Paths.get("data", "data.txt");
    private static final Path RESULT_DIR = Paths.get("result");
    private static final Path PDF_FILE = RESULT_DIR.resolve("cd.pdf");

    public static void main(String[] args) {
        try {
            AlbumCoverData cover = AlbumCoverData.fromFile(DATA_FILE);
            Files.createDirectories(RESULT_DIR);
            Files.deleteIfExists(PDF_FILE);

            WebDriverManager.chromedriver().setup();
            WebDriver driver = new ChromeDriver(chromeOptions(RESULT_DIR));
            try {
                PaperCdCasePage page = new PaperCdCasePage(driver);
                page.open();
                page.fillCover(cover);
                page.selectA4JewelCase();
                page.submit();

                DownloadWatcher watcher = new DownloadWatcher(RESULT_DIR);
                Path downloaded = watcher.waitForPdf(30);
                watcher.storeAs(downloaded, PDF_FILE);
                System.out.println("PDF saved to " + PDF_FILE.toAbsolutePath());
            } finally {
                driver.quit();
            }
        } catch (Exception ex) {
            System.err.println("Could not generate CD cover PDF");
            ex.printStackTrace();
        }
    }

    private static ChromeOptions chromeOptions(Path downloadDir) {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--ignore-certificate-errors");
        options.setExperimentalOption("prefs", BrowserPreferences.forDownloads(downloadDir));
        return options;
    }
}
