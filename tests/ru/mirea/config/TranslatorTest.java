package ru.mirea.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Тесты всех корректных конструкций языка, в том числе вложенных.
 */
class TranslatorTest {

    /**
     * Собирает ожидаемый TOML из строк.
     *
     * @param lines строки результата
     * @return текст TOML с переводами строк текущей системы
     */
    private static String toml(String... lines) {
        StringBuilder text = new StringBuilder();
        for (String line : lines) {
            text.append(line).append(System.lineSeparator());
        }
        return text.toString();
    }

    @Test
    void emptyInputGivesEmptyOutput() {
        assertEquals("", Translator.translate(""));
    }

    @Test
    void numberConstant() {
        assertEquals(toml("port = 8080"),
                Translator.translate("(def port 8080)"));
    }

    @Test
    void nameWithUnderscore() {
        assertEquals(toml("max_users = 5"),
                Translator.translate("(def max_users 5)"));
    }

    @Test
    void severalConstantsKeepOrder() {
        assertEquals(toml("b = 2", "a = 1"),
                Translator.translate("(def b 2)\n(def a 1)"));
    }

    @Test
    void emptyArray() {
        assertEquals(toml("list = []"),
                Translator.translate("(def list ({ }))"));
    }

    @Test
    void arrayOfNumbers() {
        assertEquals(toml("list = [1, 2, 3]"),
                Translator.translate("(def list ({ 1, 2, 3 }))"));
    }

    @Test
    void arrayWithoutSpaces() {
        assertEquals(toml("list = [1, 2]"),
                Translator.translate("(def list({1,2}))"));
    }

    @Test
    void nestedArrays() {
        assertEquals(toml("m = [[1, 2], [3, [4, 5]], []]"),
                Translator.translate(
                        "(def m ({ ({1, 2}), ({3, ({4, 5})}), ({}) }))"));
    }

    @Test
    void multilineComment() {
        String source = "/* настройки\n   сервера */\n(def port 80)";
        assertEquals(toml("port = 80"), Translator.translate(source));
    }

    @Test
    void commentInsideArray() {
        assertEquals(toml("a = [1, 2]"),
                Translator.translate("(def a ({ 1, /* второй */ 2 }))"));
    }

    @Test
    void additionWithConstant() {
        assertEquals(toml("port = 8080", "next = 8081"),
                Translator.translate("(def port 8080)\n"
                        + "(def next |port 1 +|)"));
    }

    @Test
    void maxFunction() {
        assertEquals(toml("a = 7", "b = 7"),
                Translator.translate("(def a |3 7 max|)\n(def b |7 3 max|)"));
    }

    @Test
    void modFunction() {
        assertEquals(toml("rest = 2"),
                Translator.translate("(def rest |17 5 mod|)"));
    }

    @Test
    void chainOfOperations() {
        assertEquals(toml("x = 10"),
                Translator.translate("(def x |1 2 + 3 + 10 max|)"));
    }

    @Test
    void expressionInsideNestedArray() {
        String source = "(def n 5)\n"
                + "(def a ({ |n 1 +|, ({ |n 3 mod|, 9 }) }))";
        assertEquals(toml("n = 5", "a = [6, [2, 9]]"),
                Translator.translate(source));
    }

    @Test
    void expressionReturnsArrayConstant() {
        String source = "(def a ({ 1, 2 }))\n(def b |a|)";
        assertEquals(toml("a = [1, 2]", "b = [1, 2]"),
                Translator.translate(source));
    }
}
