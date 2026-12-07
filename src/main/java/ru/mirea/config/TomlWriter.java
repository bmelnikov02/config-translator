package ru.mirea.config;

import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

/**
 * Превращает вычисленные константы в текст формата TOML.
 */
public final class TomlWriter {

    private TomlWriter() {
    }

    /**
     * Записывает каждую константу строкой вида {@code имя = значение}.
     *
     * @param constants константы в порядке объявления
     * @return текст TOML
     */
    public static String write(Map<String, Object> constants) {
        StringBuilder toml = new StringBuilder();
        constants.forEach((name, value) -> toml.append(name)
                .append(" = ")
                .append(formatValue(value))
                .append(System.lineSeparator()));
        return toml.toString();
    }

    /**
     * Записывает одно значение: число или массив (в том числе вложенный).
     *
     * @param value число ({@link Long}) или массив ({@link List})
     * @return значение в синтаксисе TOML
     */
    static String formatValue(Object value) {
        if (value instanceof List<?> items) {
            StringJoiner array = new StringJoiner(", ", "[", "]");
            for (Object item : items) {
                array.add(formatValue(item));
            }
            return array.toString();
        }
        return String.valueOf(value);
    }
}
