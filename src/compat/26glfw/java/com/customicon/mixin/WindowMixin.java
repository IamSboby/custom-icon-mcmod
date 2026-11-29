package com.customicon.mixin;
import com.customicon.IconService;
import com.customicon.WindowIcons;
import com.mojang.blaze3d.platform.Window;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWImage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Window.class)
public abstract class WindowMixin {
    @Shadow private long handle;
    @Redirect(method = "setIcon", at = @At(value = "INVOKE", target = "Lorg/lwjgl/glfw/GLFW;glfwSetWindowIcon(JLorg/lwjgl/glfw/GLFWImage$Buffer;)V", remap = false))
    private void customicon$captureDefault(long window, GLFWImage.Buffer images) {
        WindowIcons.rememberDefaults(images);
        GLFW.glfwSetWindowIcon(window, images);
    }
    @Inject(method = "setIcon", at = @At("RETURN"))
    private void customicon$apply(CallbackInfo ci) { IconService.startup(handle); }
}


