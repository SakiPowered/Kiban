package gg.saki.kiban.command.data.parameter.impl;

import gg.saki.kiban.command.data.parameter.ParameterAdapter;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Set;

/**
 * @author ROH0N
 */
public class StringParameterAdapter implements ParameterAdapter<String> {

    @Override
    public String transform(CommandSender sender, String source) {
        return source;
    }

    @Override
    public List<String> tabComplete(Player player, Set<String> flags, String source) {
        return new PlayerParameterAdapter().tabComplete(player, flags, source);
    }

}
