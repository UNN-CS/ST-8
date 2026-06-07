package com.mycompany.app;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class App {

    public static void main(String[] args) throws Exception {

        // --- Читаем data.txt ---
        Map<String, String> data = new HashMap<String, String>();
        List<String> tracks = new ArrayList<String>();

        BufferedReader reader = new BufferedReader(new FileReader("data/data.txt"));
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.startsWith("Artist:")) {
                data.put("artist", line.substring(7).trim());
            } else if (line.startsWith("Title:")) {
                data.put("title", line.substring(6).trim());
            } else if (line.matches("Track\\d+:.*")) {
                tracks.add(line.substring(line.indexOf(":") + 1).trim());
            }
        }
        reader.close();

        System.out.println("Artist: " + data.get("artist"));
        System.out.println("Title:  " + data.get("title"));
        System.out.println("Tracks: " + tracks.size());

        // --- Настройка Chrome ---
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--ignore-certificate-errors");
        options.addArguments("--allow-insecure-localhost");

        String downloadPath = new File("result").getAbsolutePath();
        Map<String, Object> prefs = new HashMap<String, Object>();
        prefs.put("download.default_directory", downloadPath);
        prefs.put("download.prompt_for_download", false);
        prefs.put("plugins.always_open_pdf_externally", true);
        options.setExperimentalOption("prefs", prefs);

        WebDriver driver = new ChromeDriver(options);

        try {
            System.out.println("Opening papercdcase.com...");
            driver.get("http://www.papercdcase.com/index.php");
            Thread.sleep(2000);

            // --- Artist ---
            WebElement artistField = driver.findElement(
                    By.xpath("//input[@name='artist']"));
            artistField.clear();
            artistField.sendKeys(data.get("artist"));

            // --- Title ---
            WebElement titleField = driver.findElement(
                    By.xpath("//input[@name='album']"));
            titleField.clear();
            titleField.sendKeys(data.get("title"));

            // --- Треки ---
            for (int i = 0; i < tracks.size() && i < 18; i++) {
                String fieldName = "tracks[" + i + "][]";
                try {
                    List<WebElement> trackFields = driver.findElements(
                            By.xpath("//input[@name='" + fieldName + "']"));
                    if (!trackFields.isEmpty()) {
                        trackFields.get(0).clear();
                        trackFields.get(0).sendKeys(tracks.get(i));
                    }
                } catch (Exception e) {
                    System.out.println("Track " + (i + 1) + " not found");
                }
            }

            // --- A4 ---
            try {
                WebElement a4Radio = driver.findElement(
                        By.xpath("//input[@name='papersize' and @value='a4']"));
                if (!a4Radio.isSelected()) {
                    a4Radio.click();
                }
            } catch (Exception e) {
                System.out.println("A4 radio not found");
            }

            // --- Jewel Case ---
            try {
                WebElement jewelRadio = driver.findElement(
                        By.xpath("//input[@name='casetype' and @value='jewel']"));
                if (!jewelRadio.isSelected()) {
                    jewelRadio.click();
                }
            } catch (Exception e) {
                System.out.println("Jewel case radio not found");
            }

            // --- Кнопка ---
            WebElement btn = driver.findElement(
                    By.xpath("//input[@type='submit']"));
            btn.submit();

            System.out.println("Form submitted, waiting for PDF...");
            Thread.sleep(5000);
            System.out.println("Done! Check result/cd.pdf");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        } finally {
            driver.quit();
        }
    }
}
