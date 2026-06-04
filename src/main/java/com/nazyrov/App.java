package com.nazyrov;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class App {
    public static void main(String[] args) {
        System.setProperty("webdriver.chrome.driver", "C:\\chromedriver-win64\\chromedriver.exe");
        
        ChromeOptions options = new ChromeOptions();
        options.setBinary("C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe");
        options.addArguments("--ignore-certificate-errors");
        
        WebDriver driver = new ChromeDriver(options);
        
        try {
            System.out.println("=== ST-8: Paper CD Case Generator ===\n");
            
            // ?????? ?????? ?? ?????
            List<String> lines = Files.readAllLines(Paths.get("data/data.txt"));
            String artist = lines.get(0).replace("Artist: ", "");
            String title = lines.get(1).replace("Title: ", "");
            String tracksLine = lines.get(2).replace("Tracks: ", "");
            String[] tracks = tracksLine.split(",");
            
            System.out.println("Artist: " + artist);
            System.out.println("Title: " + title);
            System.out.println("Tracks: " + tracks.length);
            
            driver.get("http://www.papercdcase.com");
            Thread.sleep(2000);
            
            // ????????? Artist
            WebElement artistField = driver.findElement(By.name("artist"));
            artistField.clear();
            artistField.sendKeys(artist);
            
            // ????????? Title
            WebElement titleField = driver.findElement(By.name("title"));
            titleField.clear();
            titleField.sendKeys(title);
            
            // ????????? ????? (?? 16)
            for (int i = 0; i < Math.min(tracks.length, 16); i++) {
                WebElement trackField = driver.findElement(By.name("track" + (i + 1)));
                trackField.clear();
                trackField.sendKeys(tracks[i].trim());
            }
            
            // ???????? Jewel Case
            WebElement jewelRadio = driver.findElement(By.cssSelector("input[value='jewel']"));
            if (!jewelRadio.isSelected()) {
                jewelRadio.click();
            }
            
            // ???????? A4
            WebElement a4Radio = driver.findElement(By.cssSelector("input[value='a4']"));
            if (!a4Radio.isSelected()) {
                a4Radio.click();
            }
            
            // ???????? Western font
            WebElement westRadio = driver.findElement(By.cssSelector("input[value='west']"));
            if (!westRadio.isSelected()) {
                westRadio.click();
            }
            
            // ???????? ?????? Submit
            WebElement submitBtn = driver.findElement(By.name("submit"));
            submitBtn.click();
            
            System.out.println("\n? PDF generation requested!");
            System.out.println("The PDF should be downloaded automatically.");
            
            Thread.sleep(5000);
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            driver.quit();
        }
    }
}
