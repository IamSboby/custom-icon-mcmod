package com.customicon;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class IconTranslationsTest {
    @Test void bundledTranslationsWorkWithoutMinecraftResourceLoader() {
        assertEquals("Seleccionar imagen…", IconTranslations.fallback("es_es", "customicon.choose"));
        assertEquals("Seleccionar imagen…", IconTranslations.fallback("es_mx", "customicon.choose"));
        assertEquals("Choose image…", IconTranslations.fallback("de_de", "customicon.choose"));
    }

    @Test void everyMenuLabelHasBothLanguages() {
        for (String key : new String[]{"title", "button", "subtitle", "path", "choose", "import", "reload", "folder", "restore", "hint", "success", "error"}) {
            String full = "customicon." + key;
            for (String language : new String[]{"en_us", "es_es"}) {
                String label = IconTranslations.fallback(language, full);
                assertNotEquals(full, label);
                assertFalse(label.isBlank());
            }
        }
    }
}
