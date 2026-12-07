package ru.mirea.config;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

/**
 * Превращает синтаксическую ошибку ANTLR в {@link ConfigException}
 * с номером строки и позицией, останавливая разбор на первой ошибке.
 */
public final class SyntaxErrorListener extends BaseErrorListener {

    /** {@inheritDoc} */
    @Override
    public void syntaxError(Recognizer<?, ?> recognizer,
                            Object offendingSymbol,
                            int line,
                            int charPositionInLine,
                            String msg,
                            RecognitionException e) {
        throw new ConfigException("строка " + line + ", позиция "
                + (charPositionInLine + 1) + ": синтаксическая ошибка: "
                + msg);
    }
}
