import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;

public final class AppConfig {

    public static final Path DATA_FILE = Paths.get("data", "data.txt");
    public static final Path RESULT_DIR = Paths.get("result");
    public static final String OUTPUT_PDF_NAME = "cd.pdf";
    public static final String SITE_URL = "http://www.papercdcase.com/index.php";
    public static final int MAX_TRACKS = 16;
    public static final Duration FORM_LOAD_TIMEOUT = Duration.ofSeconds(15);
    public static final Duration DOWNLOAD_TIMEOUT = Duration.ofSeconds(20);
    public static final Duration DOWNLOAD_POLL_INTERVAL = Duration.ofMillis(500);
    public static final String PAPER_SIZE_A4 = "a4";
    public static final String TEMPLATE_JEWEL = "jewel";

    private AppConfig() {
    }
}
