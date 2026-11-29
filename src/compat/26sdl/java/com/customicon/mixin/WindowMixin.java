package com.customicon.mixin;
import com.customicon.IconService;
import com.customicon.WindowIcons;
import com.mojang.blaze3d.platform.Window;
import org.lwjgl.sdl.SDL_Surface;
import org.lwjgl.sdl.SDLVideo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Window.class)
public abstract class WindowMixin {
    @Shadow private long handle;
    @Redirect(method = "setIcon(Ljava/util/List;)V", at = @At(value = "INVOKE", target = "Lorg/lwjgl/sdl/SDLVideo;SDL_SetWindowIcon(JLorg/lwjgl/sdl/SDL_Surface;)Z", remap = false))
    private boolean customicon$captureDefault(long window, SDL_Surface surface) {
        WindowIcons.rememberDefaults(surface);
        return SDLVideo.SDL_SetWindowIcon(window, surface);
    }
    @Inject(method = "setIcon(Ljava/util/List;)V", at = @At("RETURN"))
    private void customicon$apply(CallbackInfo ci) { IconService.startup(handle); }
    @Inject(method = "close", at = @At("HEAD"))
    private void customicon$free(CallbackInfo ci) { WindowIcons.clear(); }
}
