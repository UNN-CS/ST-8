package com.mycompany.app;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.TimeoutException;

public class App {

    private static final String URL = "http://www.papercdcase.com";

    private static final By ARTIST     = By.name("artist");
    private static final By TITLE      = By.name("title");
    private static final By TYPE_JEWEL = By.cssSelector("input[name='template'][value='jewel']");
    private static final By PAPER_A4   = By.cssSelector("input[name='size'][value='a4']");
    private static final By SUBMIT     = By.name("submit");

    private static final int MAX_TRACKS = 16;

    public static void main(String[] args) throws Exception {
        List<String> lines = readData(Path.of("data", "data.txt"));
        String artist = lines.get(0);
        String title = lines.get(1);
        List<String> tracks = lines.subList(2, lines.size());

        Path resultDir = Path.of("result").toAbsolutePath();
        Files.createDirectories(resultDir);

        WebDriver driver = createDriver(resultDir);
        try {
            try {
                driver.get(URL);
            } catch (TimeoutException ignored) {
                System.out.println("Загрузка прервана по таймауту — продолжаем (форма уже есть)");
            }

            driver.findElement(ARTIST).sendKeys(artist);
            driver.findElement(TITLE).sendKeys(title);

            for (int i = 0; i < tracks.size() && i < MAX_TRACKS; i++) {
                driver.findElement(By.name("track" + (i + 1))).sendKeys(tracks.get(i));
            }

            driver.findElement(TYPE_JEWEL).click();
            driver.findElement(PAPER_A4).click();

            WebElement button = driver.findElement(SUBMIT);
            button.submit();

            Path downloaded = waitForPdf(resultDir, Duration.ofSeconds(40));
            Path target = resultDir.resolve("cd.pdf");
            Files.move(downloaded, target, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("PDF сохранён: " + target);
        } catch (Exception e) {
            System.out.println("Error: " + e);
        } finally {
            driver.quit();
        }
    }

    private static WebDriver createDriver(Path downloadDir) {
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", downloadDir.toString());
        prefs.put("download.prompt_for_download", false);
        prefs.put("plugins.always_open_pdf_externally", true);

        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("prefs", prefs);
        options.setAcceptInsecureCerts(true);
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--no-sandbox");

        WebDriver driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(20));
        return driver;
    }

    private static Path waitForPdf(Path dir, Duration timeout) throws Exception {
        long deadline = System.currentTimeMillis() + timeout.toMillis();
        while (System.currentTimeMillis() < deadline) {
            try (var stream = Files.list(dir)) {
                var pdf = stream
                        .filter(p -> p.toString().toLowerCase().endsWith(".pdf"))
                        .filter(p -> !p.getFileName().toString().equals("cd.pdf"))
                        .findFirst();
                if (pdf.isPresent()) {
                    return pdf.get();
                }
            }
            Thread.sleep(500);
        }
        throw new IllegalStateException("PDF не появился в " + dir);
    }

    private static List<String> readData(Path path) throws Exception {
        List<String> result = new ArrayList<>();
        for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
            String trimmed = line.strip();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return result;
    }
}
