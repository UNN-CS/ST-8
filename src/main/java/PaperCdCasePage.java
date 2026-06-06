import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class PaperCdCasePage {

    private static final String SITE_URL = "http://www.papercdcase.com/index.php";

    private static final By ARTIST_FIELD   = By.name("artist");
    private static final By TITLE_FIELD    = By.name("title");
    private static final By SIZE_A4        = By.xpath("//input[@name='size' and @value='a4']");
    private static final By TEMPLATE_JEWEL = By.xpath("//input[@name='template' and @value='jewel']");
    private static final By FORCE_SAVE_AS  = By.name("force_saveas");
    private static final By SUBMIT_BUTTON  = By.name("submit");

    private final WebDriver driver;

    public PaperCdCasePage(WebDriver driver) {
        this.driver = driver;
    }

    public void open() {
        driver.get(SITE_URL);
    }

    public void fill(CdCaseData data) {
        setField(ARTIST_FIELD, data.getArtist());
        setField(TITLE_FIELD, data.getAlbumTitle());
        fillTracks(data.getTracks());
        selectIfNeeded(SIZE_A4);
        selectIfNeeded(TEMPLATE_JEWEL);
        selectIfNeeded(FORCE_SAVE_AS);
    }

    public void submit() {
        driver.findElement(SUBMIT_BUTTON).submit();
    }

    private void setField(By locator, String value) {
        WebElement field = driver.findElement(locator);
        field.clear();
        field.sendKeys(value);
    }

    private void fillTracks(List<String> tracks) {
        for (int i = 0; i < tracks.size(); i++) {
            driver.findElement(By.name("track" + (i + 1))).sendKeys(tracks.get(i));
        }
    }

    private void selectIfNeeded(By locator) {
        WebElement el = driver.findElement(locator);
        if (!el.isSelected()) {
            el.click();
        }
    }
}
