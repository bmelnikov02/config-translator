package ru.mirea.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;

/**
 * Тесты разбора ключей командной строки.
 */
class OptionsTest {

    @Test
    void shortKeys() {
        Options options = Options.parse(
                new String[] {"-i", "in.txt", "-o", "out.toml"});
        assertEquals(Path.of("in.txt"), options.input());
        assertEquals(Path.of("out.toml"), options.output());
    }

    @Test
    void longKeysInAnyOrder() {
        Options options = Options.parse(
                new String[] {"--output", "out.toml", "--input", "in.txt"});
        assertEquals(Path.of("in.txt"), options.input());
        assertEquals(Path.of("out.toml"), options.output());
    }

    @Test
    void noKeys() {
        assertThrows(ConfigException.class,
                () -> Options.parse(new String[] {}));
    }

    @Test
    void keyWithoutValue() {
        assertThrows(ConfigException.class,
                () -> Options.parse(new String[] {"-i", "in.txt", "-o"}));
    }

    @Test
    void unknownKey() {
        assertThrows(ConfigException.class,
                () -> Options.parse(new String[] {"-x", "a", "-o", "b"}));
    }
}
