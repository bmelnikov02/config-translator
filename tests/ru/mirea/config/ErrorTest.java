package ru.mirea.config;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Тесты сообщений об ошибках: синтаксических и при вычислении.
 */
class ErrorTest {

    /**
     * Проверяет, что перевод текста заканчивается ошибкой с нужными словами.
     *
     * @param source текст с ошибкой
     * @param expected фрагмент, который должен быть в сообщении
     */
    private static void assertError(String source, String expected) {
        ConfigException error = assertThrows(ConfigException.class,
                () -> Translator.translate(source));
        assertTrue(error.getMessage().contains(expected),
                "Сообщение: " + error.getMessage());
    }

    @Test
    void zeroIsNotANumber() {
        assertError("(def a 0)", "строка 1");
    }

    @Test
    void upperCaseNameIsRejected() {
        assertError("(def Port 80)", "синтаксическая ошибка");
    }

    @Test
    void missingClosingBracket() {
        assertError("(def a 1", "синтаксическая ошибка");
    }

    @Test
    void missingValue() {
        assertError("(def a)", "синтаксическая ошибка");
    }

    @Test
    void unclosedComment() {
        assertError("/* без конца\n(def a 1)", "синтаксическая ошибка");
    }

    @Test
    void unknownOperation() {
        assertError("(def a |3 1 -|)", "синтаксическая ошибка");
    }

    @Test
    void lineNumberCountsComments() {
        assertError("/*\n\n*/\n(def a 0)", "строка 4");
    }

    @Test
    void unknownConstant() {
        assertError("(def a |b 1 +|)", "неизвестная константа 'b'");
    }

    @Test
    void duplicateConstant() {
        assertError("(def a 1)\n(def a 2)", "строка 2");
    }

    @Test
    void notEnoughOperands() {
        assertError("(def a |1 +|)", "нужно два операнда");
    }

    @Test
    void tooManyValuesInExpression() {
        assertError("(def a |1 2|)", "ровно одно значение");
    }

    @Test
    void operationOnArray() {
        assertError("(def a ({ 1 }))\n(def b |a 1 +|)", "только к числам");
    }

    @Test
    void modByZero() {
        assertError("(def z |5 5 mod|)\n(def a |5 z mod|)", "деление на ноль");
    }

    @Test
    void additionOverflow() {
        assertError("(def a 9223372036854775807)\n(def b |a 1 +|)",
                "переполнение");
    }

    @Test
    void numberTooBig() {
        assertError("(def a 99999999999999999999)", "слишком большое");
    }
}
