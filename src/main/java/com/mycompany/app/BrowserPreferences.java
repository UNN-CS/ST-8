package com.mycompany.app;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

final class BrowserPreferences {
    private BrowserPreferences() {
    }

    static Map<String, Object> forDownloads(Path downloadDir) {
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", downloadDir.toAbsolutePath().toString());
        prefs.put("download.prompt_for_download", false);
        prefs.put("plugins.always_open_pdf_externally", true);
        return prefs;
    }
}
