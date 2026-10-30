package gg.saki.kiban.command.data.parameter.impl;

import gg.saki.kiban.command.data.parameter.ParameterAdapter;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public final class BooleanParameterAdapter implements ParameterAdapter<Boolean> {

    private final Map<String, Boolean> map = new HashMap<>() {{
        put("true", true);
        put("on", true);
        put("yes", true);
        put("false", false);
        put("off", false);
        put("no", false);
    }};

    @Override
    public Boolean transform(CommandSender sender, String source) {

        Boolean value = this.map.get(source.toLowerCase());

        if (value == null) {
            sender.sendMessage(ChatColor.YELLOW + source + ChatColor.RED + " is not a valid boolean.");
            return null;
        }

        return value;
    }

    @Override
    public List<String> tabComplete(Player player, Set<String> flags, String source) {
        return this.map.keySet().stream()
                .filter(it -> it.toLowerCase().startsWith(source.toLowerCase()))
                .collect(Collectors.toList());
    }

}
