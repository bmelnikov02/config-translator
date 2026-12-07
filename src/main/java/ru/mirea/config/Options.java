package ru.mirea.config;

import java.nio.file.Path;

/**
 * Настройки запуска, полученные из ключей командной строки.
 *
 * @param input путь к входному файлу на учебном языке
 * @param output путь к выходному файлу TOML
 */
public record Options(Path input, Path output) {

    /** Подсказка по запуску. */
    public static final String USAGE = System.lineSeparator()
            + "Использование: java -jar config-translator.jar"
            + " -i <входной файл> -o <выходной файл.toml>";

    /** Каждый ключ идёт в паре со своим значением. */
    private static final int PAIR = 2;

    /**
     * Разбирает аргументы командной строки.
     * Поддерживаются ключи {@code -i/--input} и {@code -o/--output}.
     *
     * @param args аргументы командной строки
     * @return настройки запуска
     * @throws ConfigException если ключи указаны неверно
     */
    public static Options parse(String[] args) {
        if (args.length % PAIR != 0) {
            throw new ConfigException("у каждого ключа должно быть значение"
                    + USAGE);
        }
        Path input = null;
        Path output = null;
        for (int i = 0; i < args.length; i += PAIR) {
            Path value = Path.of(args[i + 1]);
            switch (args[i]) {
                case "-i", "--input" -> input = value;
                case "-o", "--output" -> output = value;
                default -> throw new ConfigException(
                        "неизвестный ключ " + args[i] + USAGE);
            }
        }
        if (input == null || output == null) {
            throw new ConfigException("нужно указать ключи -i и -o" + USAGE);
        }
        return new Options(input, output);
    }
}
