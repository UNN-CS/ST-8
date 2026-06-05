import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;

public class App {

    static final String PAGE_URL  = "http://www.papercdcase.com/index.php";
    static final String DATA_FILE = "data/data.txt";
    static final String PDF_OUT   = "result/cd.pdf";

    public static void main(String[] args) throws Exception {
        List<String> lines = loadData(DATA_FILE);

        String artist = lines.get(0);
        String album  = lines.get(1);
        List<String> tracks = lines.subList(2, lines.size());

        WebDriver driver = openBrowser();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        try {
            driver.get(PAGE_URL);

            fillForm(driver, artist, album, tracks);

            String pdfUrl = waitForPdf(driver);
            downloadPdf(pdfUrl, PDF_OUT);

            System.out.println("PDF сохранён: " + PDF_OUT);
        } finally {
            driver.quit();
        }
    }

    static List<String> loadData(String path) throws IOException {
        List<String> result = new ArrayList<>();
        for (String line : Files.readAllLines(Paths.get(path))) {
            String s = line.trim();
            if (!s.isEmpty()) {
                result.add(s);
            }
        }
        return result;
    }

    static WebDriver openBrowser() {
        ChromeOptions opts = new ChromeOptions();
        opts.addArguments("--ignore-certificate-errors");
        opts.addArguments("--allow-running-insecure-content");
        return new ChromeDriver(opts);
    }

    static void fillForm(WebDriver driver, String artist, String album, List<String> tracks) {
        driver.findElement(By.name("artist")).sendKeys(artist);
        driver.findElement(By.name("title")).sendKeys(album);

        int total = Math.min(tracks.size(), 16);
        for (int i = 0; i < total; i++) {
            driver.findElement(By.name("song" + (i + 1))).sendKeys(tracks.get(i));
        }

        pickRadio(driver, "Jewel");
        pickRadio(driver, "A4");

        WebElement btn = driver.findElement(By.xpath("//input[@type='submit']"));
        btn.submit();
    }

    static void pickRadio(WebDriver driver, String value) {
        WebElement radio = driver.findElement(
            By.xpath("//input[@type='radio'][@value='" + value + "']")
        );
        if (!radio.isSelected()) {
            radio.click();
        }
    }

    static String waitForPdf(WebDriver driver) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        wait.until(ExpectedConditions.or(
            ExpectedConditions.urlContains(".pdf"),
            ExpectedConditions.presenceOfElementLocated(
                By.xpath("//a[contains(@href, '.pdf')]"))
        ));

        String url = driver.getCurrentUrl();
        if (url.contains(".pdf")) {
            return url;
        }

        WebElement link = driver.findElement(
            By.xpath("//a[contains(@href, '.pdf')]")
        );
        return link.getAttribute("href");
    }

    static void downloadPdf(String url, String outputPath) throws IOException {
        Files.createDirectories(Paths.get(outputPath).getParent());

        URLConnection conn = new URL(url).openConnection();
        try (InputStream  in  = conn.getInputStream();
             OutputStream out = new FileOutputStream(outputPath)) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
        }
    }
}
