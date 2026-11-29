package com.customicon;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import java.nio.ByteBuffer;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
public final class WindowIcons {
    private static final List<SavedIcon> defaults = new ArrayList<>();
    private record SavedIcon(int width, int height, byte[] pixels) {}
    public static void checkPlatform() throws IOException {
        if (System.getProperty("os.name", "").toLowerCase(java.util.Locale.ROOT).contains("mac"))
            throw new IOException("macOS does not support GLFW window icons");
    }
    public static void apply(long window, ByteBuffer pixels, int width, int height) throws IOException {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            GLFWImage.Buffer icons = GLFWImage.malloc(1, stack);
            icons.get(0).width(width).height(height).pixels(pixels);
            GLFW.glfwSetWindowIcon(window, icons);
            int error = GLFW.glfwGetError(null);
            if (error != GLFW.GLFW_NO_ERROR) throw new IOException("Window system rejected the icon (GLFW " + error + ")");
        }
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
    public static void restore(long window) throws IOException {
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
}

