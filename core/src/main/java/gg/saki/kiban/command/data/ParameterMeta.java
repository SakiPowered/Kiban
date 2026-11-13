package gg.saki.kiban.command.data;

import gg.saki.kiban.command.processor.argument.Argument;
import gg.saki.kiban.util.Pair;
import org.bukkit.command.CommandSender;

/**
 * @author ROH0N
 */
public interface ParameterMeta {

    int getIndex();
    boolean hasPermission(CommandSender sender);
    Pair<Object, Boolean> process(int index, CommandSender sender, Argument argument);
}
