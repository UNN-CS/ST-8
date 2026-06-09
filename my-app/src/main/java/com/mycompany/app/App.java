import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class App {
    public static void main(String[] args) throws InterruptedException, IOException {

        String downloadPath = System.getProperty("user.dir") + "/result";

        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", downloadPath);
        prefs.put("download.prompt_for_download", false);
        prefs.put("plugins.always_open_pdf_externally", true); // автоматически скачивать PDF

        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("prefs", prefs);
        options.addArguments("--incognito");
        options.addArguments("--ignore-certificate-errors");

        WebDriver driver = new ChromeDriver(options);

        // чтение данных из data
        List<String> lines = Files.readAllLines(Paths.get("data/data.txt"));

        String artist = lines.get(0);
        String title = lines.get(1);

        System.out.println("Artist: " + artist);
        System.out.println("Title: " + title);
        System.out.println("Tracks count: " + (lines.size() - 2));

        driver.get("http://www.papercdcase.com");

        Thread.sleep(3000);

        driver.findElement(By.xpath("/html/body/table[2]/tbody/tr/td[1]/div/form/table/tbody/tr[1]/td[2]/input")).sendKeys(artist);
        driver.findElement(By.xpath("/html/body/table[2]/tbody/tr/td[1]/div/form/table/tbody/tr[2]/td[2]/input")).sendKeys(title);

        for (int i = 0; i < lines.size() - 2; i++) {
            String trackXPath = "//input[@name='track" + (i + 1) + "']";
            driver.findElement(By.xpath(trackXPath)).sendKeys(lines.get(i + 2));
        }
    }
}
