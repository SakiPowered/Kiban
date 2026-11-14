package gg.saki.kiban.command.data.parameter.impl;

import gg.saki.kiban.util.bukkit.ChatUtil;
import gg.saki.kiban.command.data.parameter.ParameterAdapter;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * @author ROH0N
 */
public class FloatParameterAdapter implements ParameterAdapter<Float> {

    @Override
    public Float transform(CommandSender sender, String source) {
        if (source.toLowerCase().contains("e")) {
            ChatUtil.send(sender, "<red>" + ChatUtil.escape(source) + " is not a valid number.");
            return null;
        }

        Float parsedFloat;

        try {
            parsedFloat = Float.valueOf(source);
        } catch (NumberFormatException e) {
            parsedFloat = null;
        }

        if (parsedFloat == null || parsedFloat.isNaN() || !parsedFloat.isInfinite()) {
            ChatUtil.send(sender, "<red>" + ChatUtil.escape(source) + " is not a valid number.");
            return null;
        }

        return parsedFloat;
    }

    @Override
    public List<String> tabComplete(Player player, Set<String> flags, String source) {
        return new ArrayList<>();
    }

}
