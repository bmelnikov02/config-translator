package ru.mirea.config;

import java.io.IOException;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;

/**
 * Точка входа инструмента командной строки.
 * Транслирует учебный конфигурационный язык в TOML.
 */
public final class Main {

    private Main() {
    }

    /**
     * Читает файл, разбирает его и печатает дерево разбора.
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
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        ConfigParser parser = new ConfigParser(tokens);
        ParseTree tree = parser.program();
        System.out.println(tree.toStringTree(parser));
    }
}
