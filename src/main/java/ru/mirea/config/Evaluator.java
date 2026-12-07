package ru.mirea.config;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.LongBinaryOperator;

import org.antlr.v4.runtime.ParserRuleContext;

/**
 * Обходит дерево разбора и вычисляет значения всех констант.
 * Числа представляются как {@link Long}, массивы — как {@link List}.
 */
public final class Evaluator extends ConfigBaseVisitor<Object> {

    /** Сколько операндов нужно двуместной операции. */
    private static final int BINARY_ARITY = 2;

    /** Объявленные константы в порядке объявления. */
    private final Map<String, Object> constants = new LinkedHashMap<>();

    /** Стек для вычисления постфиксного выражения. */
    private final Deque<Object> stack = new ArrayDeque<>();

    /**
     * Вычисляет все объявления программы.
     *
     * @param program корень дерева разбора
     * @return константы с вычисленными значениями
     */
    public Map<String, Object> evaluate(ConfigParser.ProgramContext program) {
        for (ConfigParser.DefinitionContext definition
                : program.definition()) {
            visit(definition);
        }
        return constants;
    }

    /** {@inheritDoc} */
    @Override
    public Object visitDefinition(ConfigParser.DefinitionContext ctx) {
        String name = ctx.NAME().getText();
        if (constants.containsKey(name)) {
            throw error(ctx, "константа '" + name + "' уже объявлена");
        }
        Object value = visit(ctx.value());
        constants.put(name, value);
        return value;
    }

    /** {@inheritDoc} */
    @Override
    public Object visitNumberValue(ConfigParser.NumberValueContext ctx) {
        return parseNumber(ctx.NUMBER().getText(), ctx);
    }

    /** {@inheritDoc} */
    @Override
    public Object visitArrayValue(ConfigParser.ArrayValueContext ctx) {
        List<Object> items = new ArrayList<>();
        for (ConfigParser.ValueContext value : ctx.array().value()) {
            items.add(visit(value));
        }
        return items;
    }

    /** {@inheritDoc} */
    @Override
    public Object visitExpressionValue(
            ConfigParser.ExpressionValueContext ctx) {
        return visit(ctx.expression());
    }

    /** {@inheritDoc} */
    @Override
    public Object visitExpression(ConfigParser.ExpressionContext ctx) {
        stack.clear();
        for (ConfigParser.ItemContext item : ctx.item()) {
            visit(item);
        }
        if (stack.size() != 1) {
            throw error(ctx, "выражение должно давать ровно одно значение,"
                    + " а получилось " + stack.size());
        }
        return stack.pop();
    }

    /** {@inheritDoc} */
    @Override
    public Object visitNumberItem(ConfigParser.NumberItemContext ctx) {
        stack.push(parseNumber(ctx.NUMBER().getText(), ctx));
        return null;
    }

    /** {@inheritDoc} */
    @Override
    public Object visitNameItem(ConfigParser.NameItemContext ctx) {
        String name = ctx.NAME().getText();
        if (!constants.containsKey(name)) {
            throw error(ctx, "неизвестная константа '" + name + "'");
        }
        stack.push(constants.get(name));
        return null;
    }

    /** {@inheritDoc} */
    @Override
    public Object visitPlusItem(ConfigParser.PlusItemContext ctx) {
        return applyBinary(ctx, "+", Math::addExact);
    }

    /** {@inheritDoc} */
    @Override
    public Object visitMaxItem(ConfigParser.MaxItemContext ctx) {
        return applyBinary(ctx, "max", Math::max);
    }

    /** {@inheritDoc} */
    @Override
    public Object visitModItem(ConfigParser.ModItemContext ctx) {
        return applyBinary(ctx, "mod", Math::floorMod);
    }

    /**
     * Снимает два числа со стека, применяет операцию и кладёт результат.
     *
     * @param ctx место операции в тексте (для сообщения об ошибке)
     * @param name имя операции
     * @param operation сама операция
     * @return всегда {@code null}: результат остаётся на стеке
     */
    private Object applyBinary(ParserRuleContext ctx, String name,
                               LongBinaryOperator operation) {
        if (stack.size() < BINARY_ARITY) {
            throw error(ctx, "операции '" + name + "' нужно два операнда");
        }
        long right = toNumber(stack.pop(), name, ctx);
        long left = toNumber(stack.pop(), name, ctx);
        try {
            stack.push(operation.applyAsLong(left, right));
        } catch (ArithmeticException e) {
            throw error(ctx, "операция '" + name
                    + "' не выполнена: переполнение или деление на ноль");
        }
        return null;
    }

    /**
     * Проверяет, что значение — число.
     *
     * @param value значение со стека
     * @param operation имя операции (для сообщения об ошибке)
     * @param ctx место в тексте
     * @return значение как число
     */
    private long toNumber(Object value, String operation,
                          ParserRuleContext ctx) {
        if (value instanceof Long number) {
            return number;
        }
        throw error(ctx, "операция '" + operation
                + "' применима только к числам, а не к массивам");
    }

    /**
     * Превращает текст числа в число.
     *
     * @param text текст числа
     * @param ctx место в тексте
     * @return число
     */
    private Long parseNumber(String text, ParserRuleContext ctx) {
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException e) {
            throw error(ctx, "слишком большое число " + text);
        }
    }

    /**
     * Создаёт ошибку с номером строки.
     *
     * @param ctx место ошибки в тексте
     * @param message описание ошибки
     * @return готовое исключение
     */
    private ConfigException error(ParserRuleContext ctx, String message) {
        return new ConfigException(
                "строка " + ctx.getStart().getLine() + ": " + message);
    }
}
