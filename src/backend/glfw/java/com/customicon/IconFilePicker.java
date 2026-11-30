package com.customicon;
import java.nio.file.Path;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;
/** Modal native dialog; cancellation leaves the current icon untouched. */
public final class IconFilePicker {
    private IconFilePicker() {}
    public static java.util.concurrent.CompletableFuture<Path> choose(String title, long window) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            var filters = stack.mallocPointer(1);
            filters.put(stack.UTF8("*.png")).flip();
            String selected = TinyFileDialogs.tinyfd_openFileDialog(title,
                IconService.root().toString() + java.io.File.separator, filters, "PNG (*.png)", false);
            return java.util.concurrent.CompletableFuture.completedFuture(selected == null ? null : Path.of(selected));
        }
    }
}
