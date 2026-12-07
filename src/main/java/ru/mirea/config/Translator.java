package ru.mirea.config;

import java.util.Map;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

/**
 * Полный перевод текста учебного языка в TOML:
 * разбор, вычисление констант и запись результата.
 */
public final class Translator {

    private Translator() {
    }

    /**
     * Переводит текст учебного языка в текст TOML.
     *
     * @param source текст на учебном конфигурационном языке
     * @return текст в формате TOML
     * @throws ConfigException если в тексте есть ошибки
     */
    public static String translate(String source) {
        SyntaxErrorListener listener = new SyntaxErrorListener();

        ConfigLexer lexer = new ConfigLexer(CharStreams.fromString(source));
        lexer.removeErrorListeners();
        lexer.addErrorListener(listener);

        ConfigParser parser = new ConfigParser(new CommonTokenStream(lexer));
        parser.removeErrorListeners();
        parser.addErrorListener(listener);

        ConfigParser.ProgramContext tree = parser.program();
        Map<String, Object> constants = new Evaluator().evaluate(tree);
        return TomlWriter.write(constants);
    }
}
