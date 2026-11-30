package com.customicon;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;
public final class IconText {
    private IconText() {}
    public static Component of(String key, Object... args) {
        String language = Minecraft.getInstance().getLanguageManager().getSelected();
        return Component.translatableWithFallback(key, IconTranslations.fallback(language, key), args);
    }
}
