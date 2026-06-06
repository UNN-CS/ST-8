import java.util.List;

public class CdCaseData {

    private final String artist;
    private final String albumTitle;
    private final List<String> tracks;

    public CdCaseData(String artist, String albumTitle, List<String> tracks) {
        this.artist = artist;
        this.albumTitle = albumTitle;
        this.tracks = List.copyOf(tracks);
    }

    public String getArtist() { return artist; }
    public String getAlbumTitle() { return albumTitle; }
    public List<String> getTracks() { return tracks; }
}
