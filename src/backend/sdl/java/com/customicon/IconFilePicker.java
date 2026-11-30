package com.customicon;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.ByteBuffer;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;
import org.lwjgl.sdl.SDLDialog;
import org.lwjgl.sdl.SDLError;
import org.lwjgl.sdl.SDL_DialogFileCallback;
import org.lwjgl.sdl.SDL_DialogFileFilter;
import org.lwjgl.system.MemoryUtil;

/** SDL dialogs are asynchronous. Keep the reusable callback/filter alive for the process. */
public final class IconFilePicker {
    private static final AtomicReference<CompletableFuture<Path>> PENDING = new AtomicReference<>();
    private static final ByteBuffer NAME = MemoryUtil.memUTF8("PNG (*.png)");
    private static final ByteBuffer PATTERN = MemoryUtil.memUTF8("png");
    private static final SDL_DialogFileFilter.Buffer FILTER = SDL_DialogFileFilter.calloc(1);
    private static final SDL_DialogFileCallback CALLBACK = SDL_DialogFileCallback.create((userdata, files, filter) -> {
        CompletableFuture<Path> result = PENDING.getAndSet(null);
        if (result == null) return;
        try {
            if (files == 0) {
                result.completeExceptionally(new IOException(SDLError.SDL_GetError()));
            } else {
                long first = MemoryUtil.memGetAddress(files);
                result.complete(first == 0 ? null : Path.of(MemoryUtil.memUTF8(first)));
            }
        } catch (Exception e) { result.completeExceptionally(e); }
    });
    static { FILTER.get(0).name(NAME).pattern(PATTERN); }
    private IconFilePicker() {}
    public static CompletableFuture<Path> choose(String title, long window) {
        CompletableFuture<Path> result = new CompletableFuture<>();
        if (!PENDING.compareAndSet(null, result)) return CompletableFuture.completedFuture(null);
        try {
            SDLDialog.SDL_ShowOpenFileDialog(CALLBACK, 0, window, FILTER, IconService.root().resolve("icon.png").toString(), false);
        } catch (RuntimeException e) {
            PENDING.compareAndSet(result, null);
            result.completeExceptionally(e);
        }
        return result;
    }
}
