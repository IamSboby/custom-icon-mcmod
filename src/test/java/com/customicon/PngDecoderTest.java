package com.customicon;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
class PngDecoderTest {
    @TempDir Path directory;
    private Path png(int size) throws IOException {
        Path file = directory.resolve("sample-" + size + ".png");
        ImageIO.write(new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB), "png", file.toFile());
        return file;
    }
    @Test void validTransparentPngDecodesToRgba() throws Exception {
        PngDecoder.decode(PngDecoder.read(png(32)), (pixels, w, h) -> {
            assertEquals(32, w); assertEquals(32, h); assertEquals(4096, pixels.remaining());
            assertEquals(0, pixels.get(3));
        });
    }
    @Test void rejectsNonPngEvenWithPngExtension() throws Exception {
        Path file = directory.resolve("fake.png"); Files.writeString(file, "This is not an image even though it has a PNG extension.");
        assertThrows(IOException.class, () -> PngDecoder.read(file));
    }
    @Test void rejectsOversizedFileBeforeDecoding() throws Exception {
        Path file = directory.resolve("large.png"); Files.write(file, new byte[4 * 1024 * 1024 + 1]);
        assertThrows(IOException.class, () -> PngDecoder.read(file));
    }
    @Test void rejectsOversizedDimensions() throws Exception {
        byte[] bytes = PngDecoder.read(png(1025));
        assertThrows(IOException.class, () -> PngDecoder.decode(bytes, (pixels, w, h) -> fail("Must not apply oversized image")));
    }
    @Test void rejectsTruncatedPngAndThenDecodesValidImage() throws Exception {
        byte[] valid = PngDecoder.read(png(16));
        assertThrows(IOException.class, () -> PngDecoder.decode(java.util.Arrays.copyOf(valid, 24), (pixels, w, h) -> fail("Must not apply corrupt image")));
        PngDecoder.decode(valid, (pixels, w, h) -> assertEquals(16, w));
    }
    @Test void propagatesApplyFailureAndRemainsUsable() throws Exception {
        byte[] valid = PngDecoder.read(png(16));
        assertThrows(IOException.class, () -> PngDecoder.decode(valid, (pixels, w, h) -> { throw new IOException("simulated window error"); }));
        PngDecoder.decode(valid, (pixels, w, h) -> assertEquals(16, h));
    }
}
