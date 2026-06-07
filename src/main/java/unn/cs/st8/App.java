package unn.cs.st8;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

public class App {

    public static void main(String[] args) {
        System.setProperty("webdriver.chrome.driver",
                "D:\\chrome\\chromedriver-win64\\chromedriver.exe");

        Path dataFile = Paths.get("data", "data.txt");
        Path resultFolder = Paths.get("result");
        Path outputPdf = resultFolder.resolve("cd.pdf");

        try {
            Files.createDirectories(resultFolder);
            DataReader.AlbumData album = DataReader.read(dataFile);

            WebDriver webDriver = new ChromeDriver(
                    CdCaseForm.buildChromeOptions(resultFolder.toAbsolutePath()));
            try {
                CdCaseForm.fillAndSubmit(webDriver, album);
                CdCaseForm.savePdfTo(resultFolder.toAbsolutePath(), outputPdf.toAbsolutePath());
                System.out.println("Обложка сохранена: " + outputPdf.toAbsolutePath());
            } finally {
                webDriver.quit();
            }
        } catch (Exception e) {
            System.out.println("Error");
            System.out.println(e.toString());
        }
    }
}
