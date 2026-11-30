package com.customicon.mixin;
import com.customicon.IconScreen;
import com.customicon.IconText;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(OptionsScreen.class)
public abstract class OptionsScreenMixin extends Screen {
    protected OptionsScreenMixin(Text title) { super(title); }
    @Inject(method = "init", at = @At("TAIL"))
    private void customicon$button(CallbackInfo ci) {
        addDrawableChild(ButtonWidget.builder(IconText.of("customicon.button"), b -> client.setScreen(new IconScreen(this)))
            .dimensions(width - 84, 4, 80, 20).build());
    }
}
