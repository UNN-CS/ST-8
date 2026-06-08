import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class CdCaseData {

    private final String artist;
    private final String title;
    private final List<String> tracks;

    public CdCaseData(String artist, String title, List<String> tracks) {
        this.artist = artist;
        this.title = title;
        this.tracks = Collections.unmodifiableList(new ArrayList<>(tracks));
    }

    public String getArtist() {
        return artist;
    }

    public String getTitle() {
        return title;
    }

    public List<String> getTracks() {
        return tracks;
    }
}
