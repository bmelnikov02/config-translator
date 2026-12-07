package ru.mirea.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;

/**
 * Точка входа инструмента командной строки.
 * Транслирует учебный конфигурационный язык в TOML.
 */
public final class Main {

    private Main() {
    }

    /**
     * Запускает транслятор и сообщает об ошибках понятным текстом.
     *
     * @param args ключи командной строки: -i входной файл, -o выходной файл
     */
    public static void main(String[] args) {
        try {
            run(args);
        } catch (ConfigException e) {
            fail(e.getMessage());
        } catch (NoSuchFileException e) {
            fail("файл не найден: " + e.getFile());
        } catch (IOException e) {
            fail("не удалось прочитать или записать файл: " + e.getMessage());
        }
    }

    /**
     * Читает входной файл, переводит его и записывает результат.
     *
     * @param args ключи командной строки
     * @throws IOException если файл не удалось прочитать или записать
     */
    private static void run(String[] args) throws IOException {
        Options options = Options.parse(args);
        String source = Files.readString(options.input());
        String toml = Translator.translate(source);
        Files.writeString(options.output(), toml);
        System.out.println("Готово: " + options.output());
    }

    /**
     * Печатает ошибку и завершает программу с кодом 1.
     *
     * @param message текст ошибки
     */
    private static void fail(String message) {
        System.err.println("Ошибка: " + message);
        System.exit(1);
    }
}
