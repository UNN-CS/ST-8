package unn.cs.st8;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class DataReader {

    public static AlbumData read(Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    lines.add(line);
                }
            }
        }

        if (lines.size() < 2) {
            throw new IOException("В data.txt нужны минимум исполнитель и название альбома");
        }

        String performer = lines.get(0);
        String albumName = lines.get(1);
        List<String> songList = new ArrayList<>();
        for (int i = 2; i < lines.size(); i++) {
            songList.add(lines.get(i));
        }
        return new AlbumData(performer, albumName, songList);
    }

    public static class AlbumData {
        public final String performer;
        public final String albumName;
        public final List<String> songList;

        public AlbumData(String performer, String albumName, List<String> songList) {
            this.performer = performer;
            this.albumName = albumName;
            this.songList = songList;
        }
    }
}
