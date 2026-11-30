package com.customicon.mixin;
import com.customicon.IconScreen;
import com.customicon.IconText;
import com.customicon.ClientUi;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(OptionsScreen.class)
public abstract class OptionsScreenMixin extends Screen {
    protected OptionsScreenMixin(Component title) { super(title); }
    @Inject(method = "init", at = @At("TAIL"))
    private void customicon$button(CallbackInfo ci) {
        addRenderableWidget(Button.builder(IconText.of("customicon.button"), b -> ClientUi.show(minecraft, new IconScreen(this)))
            .bounds(width - 84, 4, 80, 20).build());
    }
}

