package gg.saki.kiban.command.data.parameter.impl;

import gg.saki.kiban.command.data.parameter.ParameterAdapter;
import gg.saki.kiban.util.bukkit.PotionUtil;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class PotionEffectTypeParameterAdapter implements ParameterAdapter<PotionEffectType> {

    @Override
    public PotionEffectType transform(CommandSender sender, String source) {
        PotionEffectType type = PotionUtil.getByName(source);

        if (type == null) {
            sender.sendMessage(ChatColor.RED + "No potion effect type with the name \"" + source + "\" found.");
            return null;
        }

        return type;
    }

    @Override
    public List<String> tabComplete(Player player, Set<String> flags, String source) {
        List<String> completions = new ArrayList<>();
        String lowerSource = source.toLowerCase();

        for (PotionEffectType type : PotionEffectType.values()) {
            String name = PotionUtil.getName(type);

            if (name != null) {
                String formattedName = name.toLowerCase().replace(" ", "_");

                if (formattedName.startsWith(lowerSource)) {
                    completions.add(formattedName);
                }
            }
        }

        return completions;
    }
}
