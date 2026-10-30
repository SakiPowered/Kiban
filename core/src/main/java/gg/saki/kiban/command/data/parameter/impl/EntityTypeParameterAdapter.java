package gg.saki.kiban.command.data.parameter.impl;

import gg.saki.kiban.command.data.parameter.ParameterAdapter;
import gg.saki.kiban.util.entity.EntityUtil;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;


public class EntityTypeParameterAdapter implements ParameterAdapter<EntityType> {

    @Override
    public EntityType transform(CommandSender sender, String source) {
        EntityType type = EntityUtil.getByName(source);

        if (type == null) {
            sender.sendMessage(ChatColor.RED + "No entity type with the name \"" + source + "\" found.");
            return null;
        }

        return type;
    }

    @Override
    public List<String> tabComplete(Player player, Set<String> flags, String source) {
        return new ArrayList<>();
    }

}
