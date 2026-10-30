package gg.saki.kiban.command.data.parameter.impl;

import gg.saki.kiban.command.data.parameter.ParameterAdapter;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.lang.IllegalArgumentException;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class SoundParameterAdapter implements ParameterAdapter<Sound> {

    @Override
    public Sound transform(CommandSender sender, String source) {

        Sound type;
        try {
            type = Sound.valueOf(source.toUpperCase());
        } catch (IllegalArgumentException ex) {
            sender.sendMessage(ChatColor.RED + "No sound with the name \"" + source + "\" found.");
            return null;
        }

        return type;
    }

    @Override
    public List<String> tabComplete(Player player, Set<String> flags, String source) {
        return Arrays.stream(Sound.values())
                .map(Sound::name)
                .filter(name -> name.toLowerCase().startsWith(source.toLowerCase()))
                .collect(Collectors.toList());
    }

}
