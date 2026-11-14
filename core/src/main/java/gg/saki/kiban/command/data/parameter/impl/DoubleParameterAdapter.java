package gg.saki.kiban.command.data.parameter.impl;

import gg.saki.kiban.util.bukkit.ChatUtil;
import gg.saki.kiban.command.data.parameter.ParameterAdapter;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * @author ROH0N
 */
public class DoubleParameterAdapter implements ParameterAdapter<Double> {

    @Override
    public Double transform(CommandSender sender, String source) {
        if (source.toLowerCase().contains("e")) {
            ChatUtil.send(sender, "<red>" + ChatUtil.escape(source) + " is not a valid number.");
            return null;
        }

        Double value;

        try {
            value = Double.parseDouble(source);
        } catch (NumberFormatException e) {
            value = null;
        }

        if (value == null || (Double.isNaN(value) || !Double.isFinite(value))) {
            ChatUtil.send(sender, "<red>" + ChatUtil.escape(source) + " is not a valid number.");
            return null;
        }

        return value;
    }

    @Override
    public List<String> tabComplete(Player player, Set<String> flags, String source) {
        return Collections.emptyList();
    }
}
