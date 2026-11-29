package com.customicon;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.*;

/** Native icon operations must run on Minecraft's render thread. */
public final class IconService {


    private static final Path ROOT = FabricLoader.getInstance().getGameDir();
    private static final Path DISABLED = FabricLoader.getInstance().getConfigDir().resolve("customicon.disabled");
    public static boolean enabled() { return !Files.exists(DISABLED); }
    public static Path root() { return ROOT; }
    public static Path iconPath() {
        Path primary = ROOT.resolve("icon.png");
        return Files.exists(primary) ? primary : ROOT.resolve("mods/icon.png");
    }
    public static void setEnabled(boolean value, long window) throws IOException {
        if (value) {
            apply(window, iconPath());
            Files.deleteIfExists(DISABLED);
        } else {
            Files.createDirectories(DISABLED.getParent());
            Files.writeString(DISABLED, "Custom Icon disabled from the in-game menu.\n");
            WindowIcons.restore(window);
        }
    }
    public static void startup(long window) {
        if (!enabled() || !Files.isRegularFile(iconPath())) return;
        try { apply(window, iconPath()); }
        catch (IOException | RuntimeException e) { CustomIconClient.LOGGER.warn("Cannot apply icon.png; keeping Minecraft's icon", e); }
    }
    public static void importIcon(Path source, long window) throws IOException {
        WindowIcons.checkPlatform();
        byte[] bytes = PngDecoder.read(source);
        PngDecoder.decode(bytes, (pixels, width, height) -> {});
        Path target = ROOT.resolve("icon.png");
        Path temporary = Files.createTempFile(ROOT, "customicon-", ".png");
        try {
            Files.write(temporary, bytes);
            if (Files.exists(target)) Files.copy(target, ROOT.resolve("icon.previous.png"), StandardCopyOption.REPLACE_EXISTING);
            try { Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING); }
            catch (AtomicMoveNotSupportedException e) { Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(temporary); }
        setEnabled(true, window);
    }
    public static void apply(long window, Path path) throws IOException {
        WindowIcons.checkPlatform();
        PngDecoder.decode(PngDecoder.read(path), (pixels, width, height) -> WindowIcons.apply(window, pixels, width, height));
    }
}
