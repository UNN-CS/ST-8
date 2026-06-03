import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class App {

    public static void main(String[] args) {

        System.setProperty(
                "webdriver.chrome.driver",
                "C:\\Users\\aa\\Downloads\\chromedriver-win64\\chromedriver-win64\\chromedriver.exe");

        ChromeOptions browserSettings = new ChromeOptions();
        browserSettings.setAcceptInsecureCerts(true);

        String storageFolder = System.getProperty("user.dir") + "\\result";

        Map<String, Object> userPreferences = new HashMap<>();

        userPreferences.put("download.default_directory", storageFolder);
        userPreferences.put("download.prompt_for_download", false);
        userPreferences.put("download.directory_upgrade", true);
        userPreferences.put("plugins.always_open_pdf_externally", true);
        userPreferences.put("profile.default_content_settings.popups", 0);

        browserSettings.setExperimentalOption("prefs", userPreferences);
        browserSettings.addArguments("--remote-allow-origins=*");

        WebDriver webNavigator = new ChromeDriver(browserSettings);

        webNavigator.manage().timeouts()
                .implicitlyWait(Duration.ofSeconds(30));

        try {
            webNavigator.get("https://www.papercdcase.com");

            List<String> fileEntries = Files.readAllLines(Paths.get("data/data.txt"));

            String performerName = fileEntries.get(0);
            String recordTitle = fileEntries.get(1);
            
            WebElement performerInput = webNavigator.findElement(By.xpath(
                    "/html/body/table[2]/tbody/tr/td[1]/div/form/table/tbody/tr[1]/td[2]/input"));

            performerInput.sendKeys(performerName);
            
            WebElement albumInput = webNavigator.findElement(By.xpath(
                    "/html/body/table[2]/tbody/tr/td[1]/div/form/table/tbody/tr[2]/td[2]/input"));

            albumInput.sendKeys(recordTitle);

            for (int idx = 3; idx < fileEntries.size(); idx++) {

                int trackPosition = idx - 2;

                WebElement songField = webNavigator.findElement(By.xpath(
                        "/html/body/table[2]/tbody/tr/td[1]/div/form/table/tbody/tr[3]/td[2]/table/tbody/tr/td[1]/table/tbody/tr["
                                + trackPosition +
                                "]/td[2]/input"));

                songField.sendKeys(fileEntries.get(idx));
            }

            WebElement caseTypeOption = webNavigator.findElement(By.xpath(
                    "/html/body/table[2]/tbody/tr/td[1]/div/form/table/tbody/tr[4]/td[2]/input[2]"));

            caseTypeOption.click();
            
            WebElement paperSizeOption = webNavigator.findElement(By.xpath(
                    "/html/body/table[2]/tbody/tr/td[1]/div/form/table/tbody/tr[5]/td[2]/input[2]"));

            paperSizeOption.click();
            
            WebElement generateButton = webNavigator.findElement(By.xpath(
                    "/html/body/table[2]/tbody/tr/td[1]/div/form/p/input"));

            generateButton.click();
            
            Thread.sleep(5000);
            
            boolean isDownloadCompleted = false;
            
            for (int attempt = 0; attempt < 60; attempt++) {
                File targetFolder = new File("result");
                File[] existingFiles = targetFolder.listFiles();
                boolean hasTempFile = false;
                
                if (existingFiles != null) {
                    for (File currentFile : existingFiles) {
                        if (currentFile.getName().endsWith(".crdownload")) {
                            hasTempFile = true;
                        }
                    }
                    
                    if (!hasTempFile) {
                        for (File currentFile : existingFiles) {

                            if (currentFile.getName().endsWith(".pdf")) {

                                File finalDocument = new File("result/cd.pdf");

                                if (finalDocument.exists()) {
                                    finalDocument.delete();
                                }

                                boolean isRenamed = currentFile.renameTo(finalDocument);
                                if (isRenamed) {
                                    System.out.println("PDF saved: result/cd.pdf");
                                    isDownloadCompleted = true;
                                }
                                break;
                            }
                        }
                    }
                }
                
                if (isDownloadCompleted) {
                    break;
                }
                Thread.sleep(1000);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            webNavigator.quit();
        }
    }
}
