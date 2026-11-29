package com.customicon;
import java.io.IOException;
import java.nio.ByteBuffer;
import org.lwjgl.sdl.*;
public final class WindowIcons {
    private static SDL_Surface original;
    public static void checkPlatform() {}
    public static void clear() {
        if (original != null) { SDLSurface.SDL_DestroySurface(original); original = null; }
    }
    public static void rememberDefaults(SDL_Surface surface) {
        clear();
        original = SDLSurface.SDL_DuplicateSurface(surface);
        if (original == null) CustomIconClient.LOGGER.warn("Could not preserve original window icon: {}", SDLError.SDL_GetError());
    }
    public static void restore(long window) throws IOException {
        if (original == null) throw new IOException("Original icon was not captured; restart Minecraft to restore it");
        if (!SDLVideo.SDL_SetWindowIcon(window, original)) throw new IOException(SDLError.SDL_GetError());
    }
    public static void apply(long window, ByteBuffer pixels, int width, int height) throws IOException {
        SDL_Surface surface = SDLSurface.SDL_CreateSurfaceFrom(width, height, SDLPixels.SDL_PIXELFORMAT_RGBA32, pixels, width * 4);
        if (surface == null) throw new IOException(SDLError.SDL_GetError());
        try {
            if (!SDLVideo.SDL_SetWindowIcon(window, surface)) throw new IOException(SDLError.SDL_GetError());
        } finally { SDLSurface.SDL_DestroySurface(surface); }
    }
}
