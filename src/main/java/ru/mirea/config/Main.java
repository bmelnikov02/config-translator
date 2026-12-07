package ru.mirea.config;

import java.io.IOException;
import java.util.Map;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

/**
 * Точка входа инструмента командной строки.
 * Транслирует учебный конфигурационный язык в TOML.
 */
public final class Main {

    private Main() {
    }

    /**
     * Читает файл, разбирает его, вычисляет константы и печатает их.
     *
     * @param args первый аргумент — путь к входному файлу
     * @throws IOException если файл не удалось прочитать
     */
    public static void main(String[] args) throws IOException {
        if (args.length == 0) {
            System.err.println("Укажите путь к входному файлу");
            System.exit(1);
        }
        CharStream input = CharStreams.fromFileName(args[0]);
        ConfigLexer lexer = new ConfigLexer(input);
        ConfigParser parser = new ConfigParser(new CommonTokenStream(lexer));
        ConfigParser.ProgramContext tree = parser.program();
        if (parser.getNumberOfSyntaxErrors() > 0) {
            System.exit(1);
        }
        try {
            Map<String, Object> constants = new Evaluator().evaluate(tree);
            constants.forEach((name, value) ->
                    System.out.println(name + " = " + value));
        } catch (ConfigException e) {
            System.err.println("Ошибка: " + e.getMessage());
            System.exit(1);
        }
    }
}
