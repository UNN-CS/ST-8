import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class App {

    public static void main(String[] args) throws Exception {

        // Создаём папку result, если её нет
        if (!Files.exists(Paths.get("result"))) {
            Files.createDirectories(Paths.get("result"));
        }
        String downloadPath = Paths.get("result").toAbsolutePath().toString();

        // Читаем данные из файла
        List<String> lines = readData("data/data.txt");
        String artist = lines.get(0);
        String title  = lines.get(1);
        List<String> tracks = lines.subList(2, lines.size());

        ChromeOptions options = createChromeOptions(downloadPath);
        WebDriver driver = new ChromeDriver(options);

        try {
            driver.get("http://www.papercdcase.com/index.php");

            // Ждём, пока загрузится форма
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            wait.until(ExpectedConditions.presenceOfElementLocated(By.name("artist")));

            // Заполняем поля Artist и Title
            driver.findElement(By.name("artist")).sendKeys(artist);
            driver.findElement(By.name("title")).sendKeys(title);

            // Заполняем треки
            // Поля на сайте называются track1, track2, ..., track16 (не track[0]!)
            // XPath для проверки: //input[@name='track1']
            for (int i = 0; i < tracks.size() && i < 16; i++) {
                WebElement trackField = driver.findElement(By.name("track" + (i + 1)));
                trackField.sendKeys(tracks.get(i));
            }

            // Выбираем формат бумаги A4
            // radio: name="size", value="a4"
            driver.findElement(By.cssSelector("input[name='size'][value='a4']")).click();

            // Выбираем тип коробки: Jewel Case
            // radio: name="template", value="jewel"
            driver.findElement(By.cssSelector("input[name='template'][value='jewel']")).click();

            // Отмечаем чекбокс "force save as" — гарантирует скачивание PDF, а не открытие
            WebElement forceCheckbox = driver.findElement(By.name("force_saveas"));
            if (!forceCheckbox.isSelected()) {
                forceCheckbox.click();
            }

            // Нажимаем кнопку генерации (кнопка — тип image, не submit)
            // XPath: //input[@name='submit'] или //input[@type='image']
            driver.findElement(By.name("submit")).click();

            // Ждём, пока PDF скачается (таймаут 20 секунд)
            waitForDownload(downloadPath, 20);

            // Переименовываем скачанный файл в cd.pdf
            renameToCdPdf(downloadPath);

            System.out.println("Файл сохранён в result/cd.pdf");

        } finally {
            driver.quit();
        }
    }

    static List<String> readData(String filePath) throws IOException {
        List<String> lines = new ArrayList<>();
        BufferedReader reader = new BufferedReader(new FileReader(filePath));
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (!line.isEmpty()) {
                lines.add(line);
            }
        }
        reader.close();
        return lines;
    }

    static ChromeOptions createChromeOptions(String downloadDir) {
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", downloadDir);
        prefs.put("download.prompt_for_download", false);
        // Скачивать PDF в файл, а не открывать во встроенном просмотрщике
        prefs.put("plugins.always_open_pdf_externally", true);

        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("prefs", prefs);
        // Игнорируем ошибку истёкшего SSL-сертификата на сайте
        options.addArguments("--ignore-certificate-errors");
        return options;
    }

    static void waitForDownload(String downloadDir, int timeoutSeconds) throws InterruptedException {
        long deadline = System.currentTimeMillis() + timeoutSeconds * 1000L;
        while (System.currentTimeMillis() < deadline) {
            File dir = new File(downloadDir);
            // Ищем .pdf файл, который уже полностью скачан (не .crdownload)
            File[] files = dir.listFiles((d, name) -> name.endsWith(".pdf"));
            if (files != null && files.length > 0) {
                return;
            }
            Thread.sleep(500);
        }
        throw new RuntimeException("PDF не скачался за " + timeoutSeconds + " секунд");
    }

    static void renameToCdPdf(String downloadDir) {
        File dir = new File(downloadDir);
        File target = new File(downloadDir, "cd.pdf");

        // Если cd.pdf уже есть — ничего не делаем
        if (target.exists()) {
            return;
        }

        File[] pdfs = dir.listFiles((d, name) -> name.endsWith(".pdf"));
        if (pdfs != null && pdfs.length > 0) {
            pdfs[0].renameTo(target);
        }
    }
}
