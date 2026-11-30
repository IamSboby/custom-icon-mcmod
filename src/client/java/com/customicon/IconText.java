package com.customicon;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
public final class IconText {
    private IconText() {}
    public static Text of(String key, Object... args) {
        String language = MinecraftClient.getInstance().getLanguageManager().getLanguage();
        return Text.translatableWithFallback(key, IconTranslations.fallback(language, key), args);
    }
}
