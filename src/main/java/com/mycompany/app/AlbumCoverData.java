package com.mycompany.app;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

final class AlbumCoverData {
    private static final String ARTIST_PREFIX = "Artist:";
    private static final String TITLE_PREFIX = "Title:";
    private static final String TRACKS_PREFIX = "Tracks:";
    private static final int MAX_TRACKS = 18;

    private final String artist;
    private final String title;
    private final List<String> tracks;

    private AlbumCoverData(String artist, String title, List<String> tracks) {
        this.artist = artist;
        this.title = title;
        this.tracks = List.copyOf(tracks);
    }

    static AlbumCoverData fromFile(Path path) throws IOException {
        return parse(Files.readAllLines(path));
    }

    static AlbumCoverData parse(List<String> lines) {
        String artist = "";
        String title = "";
        List<String> tracks = new ArrayList<>();
        boolean readingTracks = false;

        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }

            if (line.startsWith(ARTIST_PREFIX)) {
                artist = afterPrefix(line, ARTIST_PREFIX);
                readingTracks = false;
            } else if (line.startsWith(TITLE_PREFIX)) {
                title = afterPrefix(line, TITLE_PREFIX);
                readingTracks = false;
            } else if (line.startsWith(TRACKS_PREFIX)) {
                readingTracks = true;
            } else if (readingTracks && tracks.size() < MAX_TRACKS) {
                tracks.add(line);
            }
        }

        if (artist.isBlank() || title.isBlank() || tracks.isEmpty()) {
            throw new IllegalArgumentException(
                    "data.txt must contain Artist, Title and at least one track");
        }
        return new AlbumCoverData(artist, title, tracks);
    }

    private static String afterPrefix(String line, String prefix) {
        return line.substring(prefix.length()).trim();
    }

    String artist() {
        return artist;
    }

    String title() {
        return title;
    }

    List<String> tracks() {
        return tracks;
    }
}
