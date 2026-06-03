package com.mycompany.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

public class AppTest {
    @Test
    public void parseReadsArtistTitleAndTracks() {
        AlbumCoverData data = AlbumCoverData.parse(List.of(
                "Artist: AURORA",
                "Title: The Gods We Can Touch",
                "Tracks:",
                "Cure For Me",
                "A Temporary High"));

        assertEquals("AURORA", data.artist());
        assertEquals("The Gods We Can Touch", data.title());
        assertEquals(List.of("Cure For Me", "A Temporary High"), data.tracks());
    }

    @Test
    public void parseTrimsBlankLinesAndTrackNames() {
        AlbumCoverData data = AlbumCoverData.parse(List.of(
                "Artist:  Metric  ",
                "",
                "Title:  Fantasies",
                "Tracks:",
                "  Help I'm Alive  "));

        assertEquals("Metric", data.artist());
        assertEquals("Fantasies", data.title());
        assertEquals(List.of("Help I'm Alive"), data.tracks());
    }

    @Test
    public void parseRejectsFileWithoutTracks() {
        assertThrows(IllegalArgumentException.class, () -> AlbumCoverData.parse(List.of(
                "Artist: AURORA",
                "Title: The Gods We Can Touch")));
    }
}
