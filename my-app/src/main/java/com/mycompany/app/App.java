package com.mycompany.app;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.time.Duration;
import java.io.*;
import java.nio.file.*;
import java.util.List;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.StandardCopyOption;

public class App {
    
    // XPath адреса элементов (на основе структуры страницы)
    private static final String XPATH_ARTIST = "//input[@name='artist']";
    private static final String XPATH_TITLE = "//input[@name='title']";
    private static final String XPATH_JEWEL_CASE = "//input[@name='template' and @value='jewel']";
    private static final String XPATH_FORMAT_A4 = "//input[@name='size' and @value='a4']";
    private static final String XPATH_SUBMIT = "//input[@name='submit']";
    
    public static void main(String[] args) {
        System.setProperty("webdriver.chrome.driver", "C:\\Users\\ilya_\\Downloads\\chromedriver-win64\\chromedriver-win64\\chromedriver.exe");
        
        WebDriver webDriver = new ChromeDriver();
        
        try {
            System.out.println("\n" + "=".repeat(60));
            System.out.println("ST-8: Генерация обложки для CD");
            System.out.println("=".repeat(60));

            String[] data = loadDataFromFile("../data/data.txt");
            String artist = data[0];
            String album = data[1];
            String[] tracks = data[2].split("\n");
            
            System.out.println("Исполнитель: " + artist);
            System.out.println("Альбом: " + album);
            System.out.println("Количество треков: " + tracks.length);

            webDriver.get("http://www.papercdcase.com");
            Thread.sleep(3000);

            WebElement artistField = webDriver.findElement(By.xpath(XPATH_ARTIST));
            artistField.clear();
            artistField.sendKeys(artist);

            WebElement titleField = webDriver.findElement(By.xpath(XPATH_TITLE));
            titleField.clear();
            titleField.sendKeys(album);

            for (int i = 0; i < tracks.length && i < 16; i++) {
                String trackNumber = String.valueOf(i + 1);
                String trackName = tracks[i].trim();
                if (trackName.matches("^\\d+\\..*")) {
                    trackName = trackName.substring(trackName.indexOf('.') + 1).trim();
                }
                WebElement trackField = webDriver.findElement(By.name("track" + trackNumber));
                trackField.clear();
                trackField.sendKeys(trackName);
            }

            WebElement jewelCase = webDriver.findElement(By.xpath(XPATH_JEWEL_CASE));
            if (!jewelCase.isSelected()) {
                jewelCase.click();
            }

            WebElement a4Format = webDriver.findElement(By.xpath(XPATH_FORMAT_A4));
            if (!a4Format.isSelected()) {
                a4Format.click();
            }

            WebElement submitButton = webDriver.findElement(By.xpath(XPATH_SUBMIT));
            submitButton.click();

            Thread.sleep(5000);

            downloadPdf(webDriver);
            
            System.out.println("\n" + "=".repeat(60));
            System.out.println("PDF сгенерирован и сохранён!");
            System.out.println("=".repeat(60));
            
            Thread.sleep(3000);
            
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
            e.printStackTrace();
        } finally {
            webDriver.quit();
        }
    }
    
    private static String[] loadDataFromFile(String filePath) throws Exception {
        Path path = Paths.get(filePath);

        if (!Files.exists(path)) {
            File parentDir = path.getParent().toFile();
            if (!parentDir.exists()) {
                parentDir.mkdirs();
            }
            try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
                writer.println("ARTIST=The Midnight Echoes");
                writer.println("ALBUM=Neon Dreams");
                writer.println("TRACKS=Starlight Avenue, Midnight Drive, Neon Lights, Echoes in the Dark, City of Dreams, Digital Rain, After Midnight, Lost in the Echo, Synthwave Sunset, Nightfall, Electric Heart, Retro Future, Memory Lane, Distant Signals, Neon Skies, The Last Dance");
            }
            System.out.println("Создан файл: " + filePath);
        }
        
        List<String> lines = Files.readAllLines(path);
        
        String artist = "";
        String album = "";
        String tracks = "";
        
        for (String line : lines) {
            if (line.startsWith("ARTIST=")) {
                artist = line.substring(7).trim();
            } else if (line.startsWith("ALBUM=")) {
                album = line.substring(6).trim();
            } else if (line.startsWith("TRACKS=")) {
                tracks = line.substring(7).trim().replace(", ", "\n");
            }
        }
        
        return new String[]{artist, album, tracks};
    }

    private static void downloadPdf(WebDriver webDriver) {
        try {
            File resultDir = new File("../result");
            if (!resultDir.exists()) {
                resultDir.mkdirs();
            }

            String pdfUrl = webDriver.getCurrentUrl();

            for (String handle : webDriver.getWindowHandles()) {
                webDriver.switchTo().window(handle);
            }

            try (InputStream in = new java.net.URL(webDriver.getCurrentUrl()).openStream()) {
                Files.copy(in, Paths.get("../result/cd.pdf"), StandardCopyOption.REPLACE_EXISTING);
            }
            
            System.out.println("PDF сохранён в: ../result/cd.pdf");
            
        } catch (Exception e) {
            System.out.println("Ошибка при сохранении PDF: " + e.getMessage());
        }
    }
}
