package gg.saki.kiban.command.data.option;

import gg.saki.kiban.command.data.ParameterMeta;
import gg.saki.kiban.command.processor.argument.Argument;
import gg.saki.kiban.util.Pair;
import lombok.Data;
import org.bukkit.command.CommandSender;
import java.util.List;

/**
 * @author ROH0N
 */
@Data
public class OptionTypeMeta implements ParameterMeta {

    private final List<String> names;
    private final String description;
    private final boolean defaultValue;
    private final String permission;
    private final int index;

    @Override
    public Pair<Object, Boolean> process(int index, CommandSender sender, Argument argument) {
        if (!this.hasPermission(sender)) {
            return new Pair<>(this.defaultValue, true);
        }

        boolean result = this.names.stream().anyMatch(argument::hasFlag);
        return new Pair<>(result, true);
    }

    @Override
    public boolean hasPermission(CommandSender sender) {
        return sender.hasPermission(this.permission);
    }
}
