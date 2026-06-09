package com.mycompany.app;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.io.File;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.List;

public class App {
    public static void main(String[] args) {
        WebDriver driver = null;

        try {
            String downloadPath = System.getProperty("user.dir") + "/result";
            File resultDir = new File(downloadPath);
            if (!resultDir.exists()) {
                resultDir.mkdirs();
            }

            ChromeOptions options = new ChromeOptions();
            options.addArguments("--ignore-certificate-errors");
            options.addArguments("--allow-insecure-localhost");
            options.addArguments("--disable-web-security");

            System.setProperty("webdriver.chrome.driver", "C:\\Users\\vadya\\Desktop\\chromedriver-win64\\chromedriver.exe");
            driver = new ChromeDriver(options);
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

            File dataFile = new File("data/data.txt");
            if (!dataFile.exists()) {
                System.err.println("Файл data/data.txt не найден!");
                return;
            }

            List<String> lines = Files.readAllLines(Paths.get("data/data.txt"));

            if (lines.size() < 3) {
                System.err.println("Файл data.txt должен содержать минимум: исполнитель, альбом и 1 трек");
                return;
            }

            String artist = lines.get(0).trim();
            String title = lines.get(1).trim();

            System.out.println("Исполнитель: " + artist);
            System.out.println("Альбом: " + title);
            System.out.println("Количество треков: " + (lines.size() - 2));

            System.out.println("Открываем страницу...");
            driver.get("http://www.papercdcase.com");

            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("form")));
            Thread.sleep(2000);

            System.out.println("Заполняем поля формы...");

            WebElement artistField = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//input[@name='artist'] | //input[contains(@name, 'artist')] | /html/body/table[2]/tbody/tr/td[1]/div/form/table/tbody/tr[1]/td[2]/input")));
            artistField.clear();
            artistField.sendKeys(artist);

            WebElement titleField = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//input[@name='title'] | //input[contains(@name, 'title')] | /html/body/table[2]/tbody/tr/td[1]/div/form/table/tbody/tr[2]/td[2]/input")));
            titleField.clear();
            titleField.sendKeys(title);

            System.out.println("Заполняем треки...");
            int trackCount = Math.min(lines.size() - 2, 18);

            for (int i = 0; i < trackCount; i++) {
                String trackText = lines.get(i + 2).trim();
                if (!trackText.isEmpty()) {
                    try {
                        WebElement trackField = driver.findElement(By.xpath("//input[@name='track" + (i + 1) + "']"));
                        trackField.clear();
                        trackField.sendKeys(trackText);
                        System.out.println("Трек " + (i + 1) + ": " + trackText);
                    } catch (Exception e) {
                        System.err.println("Не удалось найти поле для трека " + (i + 1));
                    }
                }
            }

            System.out.println("Выбираем опции...");

            try {
                WebElement jewelCase = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//input[@value='Jewel Case'] | //input[@name='case'][@value='jewel'] | /html/body/table[2]/tbody/tr/td[1]/div/form/table/tbody/tr[4]/td[2]/input[2]")));
                jewelCase.click();
                System.out.println("Выбран Jewel Case");
            } catch (Exception e) {
                System.err.println("Не удалось выбрать Jewel Case: " + e.getMessage());
            }

            try {
                WebElement a4Paper = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//input[@value='A4'] | //input[@name='paper'][@value='a4'] | /html/body/table[2]/tbody/tr/td[1]/div/form/table/tbody/tr[5]/td[2]/input[2]")));
                a4Paper.click();
                System.out.println("Выбран формат A4");
            } catch (Exception e) {
                System.err.println("Не удалось выбрать A4: " + e.getMessage());
            }

            String originalWindow = driver.getWindowHandle();

            System.out.println("Генерируем PDF...");
            WebElement submitButton = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//input[@type='submit'] | //input[@value='Create CD Cover'] | /html/body/table[2]/tbody/tr/td[1]/div/form/p/input")));
            submitButton.click();

            System.out.println("Ожидаем генерацию PDF...");
            String pdfUrl = null;

            Thread.sleep(3000);
            for (String windowHandle : driver.getWindowHandles()) {
                if (!windowHandle.equals(originalWindow)) {
                    driver.switchTo().window(windowHandle);
                    String newWindowUrl = driver.getCurrentUrl();
                    System.out.println("Найдена новая вкладка с URL: " + newWindowUrl);
                    if (newWindowUrl.contains(".pdf") || newWindowUrl.contains("pdf")) {
                        pdfUrl = newWindowUrl;
                        break;
                    }
                }
            }

            if (pdfUrl == null) {
                driver.switchTo().window(originalWindow);
                try {
                    wait.until(ExpectedConditions.urlContains(".pdf"));
                    pdfUrl = driver.getCurrentUrl();
                    System.out.println("PDF открылся в текущей вкладке: " + pdfUrl);
                } catch (Exception e) {
                    System.out.println("URL не содержит .pdf, проверяем текущий URL...");
                    String currentUrl = driver.getCurrentUrl();
                    if (currentUrl.contains(".pdf") || currentUrl.contains("pdf")) {
                        pdfUrl = currentUrl;
                    }
                }
            }

            if (pdfUrl != null && !pdfUrl.isEmpty()) {
                String downloadUrl = pdfUrl.replace("https://", "http://");
                System.out.println("Скачиваем PDF по URL: " + pdfUrl);
                Path targetPath = Paths.get(downloadPath, "cd.pdf");

                try (InputStream in = URI.create(downloadUrl).toURL().openStream()) {
                    Files.copy(in, targetPath, StandardCopyOption.REPLACE_EXISTING);
                    System.out.println("PDF успешно сохранен: " + targetPath.toAbsolutePath());
                } catch (Exception e) {
                    System.err.println("Ошибка при скачивании PDF: " + e.getMessage());
                    e.printStackTrace();
                }
            } else {
                System.err.println("Не удалось найти URL для PDF");
            }

            System.out.println("Скрипт успешно завершен!");

        } catch (Exception e) {
            System.err.println("Ошибка при выполнении скрипта: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
    }
}
