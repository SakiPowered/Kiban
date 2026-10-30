package gg.saki.kiban.command.data.parameter.impl;

import gg.saki.kiban.command.data.parameter.ParameterAdapter;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class WorldParameterAdapter implements ParameterAdapter<World> {

    @Override
    public World transform(CommandSender sender, String source) {

        World world = Bukkit.getServer().getWorld(source);

        if (world == null) {
            sender.sendMessage(ChatColor.RED + "No world with the name \"" + source + "\" found.");
            return null;
        }

        return world;
    }

    @Override
    public List<String> tabComplete(Player player, Set<String> flags, String source) {
        return Bukkit.getServer().getWorlds().stream()
                .filter(it -> it.getName().toLowerCase().startsWith(source.toLowerCase()))
                .map(World::getName)
                .collect(Collectors.toList());
    }

}
