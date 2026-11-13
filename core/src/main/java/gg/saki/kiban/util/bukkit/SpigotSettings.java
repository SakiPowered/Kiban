package gg.saki.kiban.util.bukkit;

import lombok.experimental.UtilityClass;

import java.lang.reflect.Field;

/**
 * @author ROH0N
 */
@UtilityClass
public class SpigotSettings {

    private final String DEFAULT_UNKNOWN_COMMAND =
            "Unknown command. Type \"/help\" for help.";

    private final String unknownCommand = resolveUnknownCommand();

    public String unknownCommandMessage() {
        return unknownCommand;
    }

    private String resolveUnknownCommand() {
        try {
            Class<?> config = Class.forName("org.spigotmc.SpigotConfig");
            Field field = config.getField("unknownCommandMessage");

            Object value = field.get(null);
            if (value instanceof String && !((String) value).isEmpty()) {
                return (String) value;
            }
        } catch (ReflectiveOperationException | LinkageError ignored) {
        }
        return DEFAULT_UNKNOWN_COMMAND;
    }
}
