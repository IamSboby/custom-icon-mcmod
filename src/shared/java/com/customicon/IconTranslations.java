package com.customicon;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
/** Bundled fallbacks also work without Fabric API's resource loader. */
public final class IconTranslations {
    private static final Map<String, String> EN = load("en_us");
    private static final Map<String, String> ES = load("es_es");
    private IconTranslations() {}
    private static Map<String, String> load(String language) {
        try (var stream = IconTranslations.class.getResourceAsStream("/assets/customicon/lang/" + language + ".json")) {
            if (stream == null) throw new IllegalStateException("Missing bundled language: " + language);
            return new Gson().fromJson(new InputStreamReader(stream, StandardCharsets.UTF_8),
                new TypeToken<Map<String, String>>() {}.getType());
        } catch (java.io.IOException e) { throw new IllegalStateException(e); }
    }
    public static String fallback(String language, String key) {
        return (language.startsWith("es_") ? ES : EN).getOrDefault(key, EN.getOrDefault(key, key));
    }
}
