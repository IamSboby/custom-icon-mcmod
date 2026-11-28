package com.customicon;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
/** Bounded PNG decoding; owns and releases native allocations. */
final class PngDecoder {
    static byte[] read(Path path) throws IOException {
        try (var input = Files.newInputStream(path)) {
            byte[] data = input.readNBytes(4 * 1024 * 1024 + 1);
            if (data.length > 4 * 1024 * 1024) throw new IOException("PNG must be smaller than 4 MiB");
            byte[] signature = {(byte)137,80,78,71,13,10,26,10};
            if (data.length < 24) throw new IOException("Not a PNG image");
            for (int i = 0; i < signature.length; i++) if (data[i] != signature[i]) throw new IOException("Not a PNG image");
            return data;
        }
    }
    interface PixelConsumer { void accept(ByteBuffer pixels, int width, int height) throws IOException; }
    static void decode(byte[] bytes, PixelConsumer consumer) throws IOException {
        ByteBuffer raw = MemoryUtil.memAlloc(bytes.length);
        ByteBuffer pixels = null;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            raw.put(bytes).flip();
            IntBuffer w = stack.mallocInt(1), h = stack.mallocInt(1), channels = stack.mallocInt(1);
            if (!STBImage.stbi_info_from_memory(raw, w, h, channels)) throw new IOException("Invalid PNG header");
            if (w.get(0) < 1 || h.get(0) < 1 || w.get(0) > 1024 || h.get(0) > 1024)
                throw new IOException("PNG dimensions must be between 1 and 1024 pixels");
            pixels = STBImage.stbi_load_from_memory(raw, w, h, channels, 4);
            if (pixels == null) throw new IOException("Cannot decode PNG: " + STBImage.stbi_failure_reason());
            consumer.accept(pixels, w.get(0), h.get(0));
        } finally {
            if (pixels != null) STBImage.stbi_image_free(pixels);
            MemoryUtil.memFree(raw);
        }
    }
}

