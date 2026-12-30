package io.github.raphaelgeiling.hausstudio.desktop.settings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import org.junit.jupiter.api.Test;

/** Checks that every text exists in German and English. */
class TranslationTest {

    @Test
    void germanAndEnglishHaveTheSameKeys() throws IOException {
        Properties english = load("/i18n/messages.properties");
        Properties german = load("/i18n/messages_de.properties");

        assertFalse(english.isEmpty());
        assertEquals(english.stringPropertyNames(), german.stringPropertyNames());
    }

    private static Properties load(String path) throws IOException {
        try (Reader reader =
                new InputStreamReader(
                        TranslationTest.class.getResourceAsStream(path), StandardCharsets.UTF_8)) {
            Properties texts = new Properties();
            texts.load(reader);
            return texts;
        }
    }
}
