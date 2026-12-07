package ru.mirea.config;

/**
 * Ошибка в конфигурации, обнаруженная при разборе или вычислении.
 */
public class ConfigException extends RuntimeException {

    /**
     * Создаёт ошибку с сообщением.
     *
     * @param message текст ошибки для пользователя
     */
    public ConfigException(String message) {
        super(message);
    }
}
