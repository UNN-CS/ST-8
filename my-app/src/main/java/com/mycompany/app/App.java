package com.mycompany.app;

import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class App {

    private static final String TARGET_URL = "http://www.papercdcase.com/";
    private static final String DATA_FILE = "./data/data.txt";
    private static final String RESULT_DIR = "./result";
    private static final String OUTPUT_PDF = "cd.pdf";
    private static final int MAX_TRACKS = 16;
    private static final int WAIT_TIMEOUT_SECONDS = 30;

    private static final String XPATH_ARTIST =
            "/html/body/table[2]/tbody/tr/td[1]/div/form/table/tbody/tr[1]/td[2]/input";
    private static final String XPATH_TITLE =
            "/html/body/table[2]/tbody/tr/td[1]/div/form/table/tbody/tr[2]/td[2]/input";
    private static final String XPATH_TRACK_TEMPLATE =
            "/html/body/table[2]/tbody/tr/td[1]/div/form/table/tbody/tr[3]/td[2]/"
                    + "table/tbody/tr/td[%d]/table/tbody/tr[%d]/td[2]/input";
    private static final String XPATH_JEWEL_CASE =
            "/html/body/table[2]/tbody/tr/td[1]/div/form/table/tbody/tr[4]/td[2]/input[2]";
    private static final String XPATH_A4_FORMAT =
            "/html/body/table[2]/tbody/tr/td[1]/div/form/table/tbody/tr[5]/td[2]/input[2]";
    private static final String XPATH_SUBMIT =
            "/html/body/table[2]/tbody/tr/td[1]/div/form/p/input";

    public static void main(String[] args) {
        System.out.println("=== CD Cover Generator ===\n");

        WebDriver driver = new ChromeDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(WAIT_TIMEOUT_SECONDS));

        try {
            List<String> fileLines = Files.readAllLines(Paths.get(DATA_FILE));
            String artist = fileLines.get(0).trim();
            String title = fileLines.get(1).trim();

            List<String> trackList = new ArrayList<>();
            for (int i = 2; i < fileLines.size(); i++) {
                String line = fileLines.get(i).trim();
                if (!line.isEmpty()) {
                    trackList.add(line);
                }
            }

            System.out.println("Artist: " + artist);
            System.out.println("Title:  " + title);
            System.out.println("Tracks: " + trackList.size());
            System.out.println();

            driver.get(TARGET_URL);
            System.out.println("Page loaded: " + driver.getCurrentUrl());

            driver.findElement(By.xpath(XPATH_ARTIST)).sendKeys(artist);
            driver.findElement(By.xpath(XPATH_TITLE)).sendKeys(title);

            for (int i = 0; i < trackList.size() && i < MAX_TRACKS; i++) {
                int col = (i < 8) ? 1 : 2;
                int row = (i < 8) ? (i + 1) : (i - 7);

                String trackXpath = String.format(XPATH_TRACK_TEMPLATE, col, row);
                driver.findElement(By.xpath(trackXpath)).sendKeys(trackList.get(i));
            }

            driver.findElement(By.xpath(XPATH_JEWEL_CASE)).click();
            System.out.println("Jewel Case selected");

            driver.findElement(By.xpath(XPATH_A4_FORMAT)).click();
            System.out.println("A4 format selected");

            WebElement submitButton = driver.findElement(By.xpath(XPATH_SUBMIT));
            submitButton.submit();
            System.out.println("Form submitted, waiting for PDF...");

            wait.until(ExpectedConditions.urlContains(".pdf"));
            String currentUrl = driver.getCurrentUrl();
            System.out.println("PDF URL: " + currentUrl);

            Path resultDir = Paths.get(RESULT_DIR);
            Files.createDirectories(resultDir);

            Path targetPath = resultDir.resolve(OUTPUT_PDF);
            try (InputStream in = URI.create(currentUrl).toURL().openStream()) {
                Files.copy(in, targetPath, StandardCopyOption.REPLACE_EXISTING);
            }

            System.out.println("\nSaved: " + targetPath.toAbsolutePath());

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            driver.quit();
            System.out.println("Browser closed.");
        }

        System.out.println("\n=== Done ===");
    }
}
