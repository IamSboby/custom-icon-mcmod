package com.customicon;

import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/** Native icon operations must run on Minecraft's render thread. */
public final class IconService {
    private static final List<SavedIcon> defaults = new ArrayList<>();
    private record SavedIcon(int width, int height, byte[] pixels) {}
    private static final Path ROOT = FabricLoader.getInstance().getGameDir();
    private static final Path DISABLED = FabricLoader.getInstance().getConfigDir().resolve("customicon.disabled");
    public static boolean enabled() { return !Files.exists(DISABLED); }
    public static Path root() { return ROOT; }
    public static Path iconPath() {
        Path primary = ROOT.resolve("icon.png");
        return Files.exists(primary) ? primary : ROOT.resolve("mods/icon.png");
    }
    public static void rememberDefaults(GLFWImage.Buffer images) {
        defaults.clear();
        if (images == null) return;
        for (int i = images.position(); i < images.limit(); i++) {
            GLFWImage image = images.get(i);
            byte[] bytes = new byte[Math.multiplyExact(Math.multiplyExact(image.width(), image.height()), 4)];
            image.pixels(bytes.length).get(bytes);
            defaults.add(new SavedIcon(image.width(), image.height(), bytes));
        }
    }
    public static void restore(long window) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            GLFWImage.Buffer images = GLFWImage.malloc(defaults.size(), stack);
            List<ByteBuffer> buffers = new ArrayList<>();
            try {
                for (int i = 0; i < defaults.size(); i++) {
                    SavedIcon saved = defaults.get(i);
                    ByteBuffer pixels = MemoryUtil.memAlloc(saved.pixels.length);
                    buffers.add(pixels);
                    pixels.put(saved.pixels).flip();
                    images.get(i).width(saved.width).height(saved.height).pixels(pixels);
                }
                GLFW.glfwSetWindowIcon(window, defaults.isEmpty() ? null : images);
            } finally { buffers.forEach(MemoryUtil::memFree); }
        }
    }
    public static void setEnabled(boolean value, long window) throws IOException {
        if (value) {
            apply(window, iconPath());
            Files.deleteIfExists(DISABLED);
        } else {
            Files.createDirectories(DISABLED.getParent());
            Files.writeString(DISABLED, "Custom Icon disabled from the in-game menu.\n");
            restore(window);
        }
    }
    public static void startup(long window) {
        if (!enabled() || !Files.isRegularFile(iconPath())) return;
        try { apply(window, iconPath()); }
        catch (IOException | RuntimeException e) { CustomIconClient.LOGGER.warn("Cannot apply icon.png; keeping Minecraft's icon", e); }
    }
    public static void importIcon(Path source, long window) throws IOException {
        checkPlatform();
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
    private static void checkPlatform() throws IOException {
        if (System.getProperty("os.name", "").toLowerCase(java.util.Locale.ROOT).contains("mac"))
            throw new IOException("macOS does not support GLFW window icons");
    }
    public static void apply(long window, Path path) throws IOException {
        checkPlatform();
        PngDecoder.decode(PngDecoder.read(path), (pixels, width, height) -> {
            try (MemoryStack stack = MemoryStack.stackPush()) {
                GLFWImage.Buffer icons = GLFWImage.malloc(1, stack);
                icons.get(0).width(width).height(height).pixels(pixels);
                GLFW.glfwSetWindowIcon(window, icons);
                int error = GLFW.glfwGetError(null);
                if (error != GLFW.GLFW_NO_ERROR) throw new IOException("Window system rejected the icon (GLFW " + error + ")");
            }
        });
    }
}

