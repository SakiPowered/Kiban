package gg.saki.kiban.command.data.parameter.impl;

import gg.saki.kiban.command.data.parameter.ParameterAdapter;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class IntegerParameterAdapter implements ParameterAdapter<Integer> {

    @Override
    public Integer transform(CommandSender sender, String source) {
        Integer value;
        try {
            value = Integer.parseInt(source);
        } catch (NumberFormatException e) {
            value = null;
        }

        if (value == null) {
            sender.sendMessage(ChatColor.RED + source + " is not a valid number.");
            return null;
        }

        return value;
    }

    @Override
    public List<String> tabComplete(Player player, Set<String> flags, String source) {
        return new ArrayList<>();
    }

}
