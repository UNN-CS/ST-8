import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class App {

    public static void main(String[] args) throws Exception {
        System.setProperty("webdriver.chrome.driver", "drivers/chromedriver-mac-arm64/chromedriver");

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--ignore-certificate-errors");

        WebDriver webDriver = new ChromeDriver(options);

        try {
            webDriver.get("http://www.papercdcase.com");

            List<String> lines = new ArrayList<>();
            for (String line : Files.readAllLines(new java.io.File("data/data.txt").toPath())) {
                line = line.trim();
                if (!line.isEmpty()) {
                    lines.add(line);
                }
            }

            String artist = lines.get(0);
            String title = lines.get(1);

            webDriver.findElement(By.xpath("//input[@name='artist']")).sendKeys(artist);
            webDriver.findElement(By.xpath("//input[@name='title']")).sendKeys(title);

            for (int i = 2; i < lines.size() && i < 20; i++) {
                String trackName = "track" + (i - 1);
                webDriver.findElement(By.xpath("//input[@name='" + trackName + "']"))
                        .sendKeys(lines.get(i));
            }

            webDriver.findElement(By.xpath("//input[@name='size' and @value='a4']")).click();
            webDriver.findElement(By.xpath("//input[@name='template' and @value='jewel']")).click();

            WebElement btn = webDriver.findElement(By.xpath("//input[@name='submit']"));
            btn.submit();

            while (!webDriver.getCurrentUrl().contains(".pdf")) {
                Thread.sleep(500);
            }

            String pdfUrl = webDriver.getCurrentUrl();

            if (pdfUrl.startsWith("https://")) {
                pdfUrl = "http://" + pdfUrl.substring(8);
            }
            InputStream in = new URL(pdfUrl).openStream();
            FileOutputStream out = new FileOutputStream("result/cd.pdf");

            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
            }

            in.close();
            out.close();

            System.out.println("Готово, файл сохранён: result/cd.pdf");
        } catch (Exception e) {
            System.out.println("Ошибка при выполнении:");
            e.printStackTrace();
        } finally {
            webDriver.quit();
        }
    }
}
