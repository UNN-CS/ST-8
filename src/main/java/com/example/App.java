package com.example;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.nio.file.*;
import java.time.Duration;
import java.util.List;

public class App {
    // XPath (ваши, абсолютные)
    private static final String ARTIST_XPATH = "/html/body/table[2]/tbody/tr/td[1]/div/form/table/tbody/tr[1]/td[2]/input";
    private static final String TITLE_XPATH = "/html/body/table[2]/tbody/tr/td[1]/div/form/table/tbody/tr[2]/td[2]/input";
    private static final String TRACK_FIRST_TABLE = "/html/body/table[2]/tbody/tr/td[1]/div/form/table/tbody/tr[3]/td[2]/table/tbody/tr/td[1]/table/tbody/tr[%d]/td[2]/input";
    private static final String TRACK_SECOND_TABLE = "/html/body/table[2]/tbody/tr/td[1]/div/form/table/tbody/tr[3]/td[2]/table/tbody/tr/td[2]/table/tbody/tr[%d]/td[2]/input";
    private static final String JEWEL_CASE_RADIO_XPATH = "/html/body/table[2]/tbody/tr/td[1]/div/form/table/tbody/tr[4]/td[2]/input[2]";
    private static final String A4_PAPER_RADIO_XPATH = "/html/body/table[2]/tbody/tr/td[1]/div/form/table/tbody/tr[5]/td[2]/input[2]";
    private static final String SUBMIT_BUTTON_XPATH = "/html/body/table[2]/tbody/tr/td[1]/div/form/p/input";

    public static void main(String[] args) throws IOException, InterruptedException {
        ChromeOptions options = new ChromeOptions();
        String downloadPath = Paths.get(System.getProperty("user.dir"), "result").toString();
        options.setExperimentalOption("prefs", java.util.Map.of(
            "download.default_directory", downloadPath,
            "plugins.always_open_pdf_externally", true,
            "download.prompt_for_download", false
        ));
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage");

        WebDriver driver = new ChromeDriver(options);
        try {
            driver.get("http://www.papercdcase.com/");
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

            // Чтение файла: исполнитель, альбом, треки
            List<String> lines = Files.readAllLines(Paths.get("data/data.txt"));
            if (lines.size() < 2) throw new RuntimeException("Файл должен содержать исполнителя, альбом и треки");
            String artist = lines.get(0);
            String title = lines.get(1);
            List<String> tracks = lines.subList(2, lines.size());

            // Заполнение
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(ARTIST_XPATH))).sendKeys(artist);
            driver.findElement(By.xpath(TITLE_XPATH)).sendKeys(title);

            // Заполняем треки (максимум 16: 8+8)
            int maxTracks = 16;
            int toFill = Math.min(tracks.size(), maxTracks);
            for (int i = 0; i < toFill; i++) {
                String xpath;
                if (i < 8) {
                    xpath = String.format(TRACK_FIRST_TABLE, i + 1);
                } else {
                    int row = i - 8 + 1;
                    xpath = String.format(TRACK_SECOND_TABLE, row);
                }
                driver.findElement(By.xpath(xpath)).sendKeys(tracks.get(i));
            }

            // Радиокнопки
            driver.findElement(By.xpath(JEWEL_CASE_RADIO_XPATH)).click();
            driver.findElement(By.xpath(A4_PAPER_RADIO_XPATH)).click();

            // Отправка
            driver.findElement(By.xpath(SUBMIT_BUTTON_XPATH)).submit();

            // Ожидание полной загрузки PDF
            Path resultDir = Paths.get(downloadPath);
            System.out.println("Ждём PDF...");
            Path pdf = waitForPdf(resultDir, Duration.ofSeconds(60));
            if (pdf != null) {
                Path target = resultDir.resolve("cd.pdf");
                Files.move(pdf, target, StandardCopyOption.REPLACE_EXISTING);
                System.out.println("Готово: " + target.toAbsolutePath());
            } else {
                System.err.println("PDF не загрузился.");
            }
        } finally {
            Thread.sleep(2000);
            driver.quit();
        }
    }

    private static Path waitForPdf(Path dir, Duration timeout) throws InterruptedException {
        long deadline = System.currentTimeMillis() + timeout.toMillis();
        while (System.currentTimeMillis() < deadline) {
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir, "*.pdf")) {
                for (Path p : stream) {
                    String name = p.toString();
                    if (!name.endsWith(".crdownload")) {
                        return p;
                    }
                }
            } catch (IOException ignore) {}
            Thread.sleep(500);
        }
        return null;
    }
}
