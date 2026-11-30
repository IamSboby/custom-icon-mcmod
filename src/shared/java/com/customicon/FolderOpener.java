package com.customicon;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;

/** Minecraft starts AWT in headless mode, so Desktop.open is unavailable. */
public final class FolderOpener {
    private FolderOpener() {}
    public static void open(Path folder) throws IOException {
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        String command = os.contains("win") ? "explorer.exe" : os.contains("mac") ? "open" : "xdg-open";
        new ProcessBuilder(command, folder.toAbsolutePath().toString()).start();
    }
}
