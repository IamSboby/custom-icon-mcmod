package com.customicon;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
abstract class BackgroundScreen extends Screen {
    protected BackgroundScreen(Text title) { super(title); }
    protected void drawMenuBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
    }
}
