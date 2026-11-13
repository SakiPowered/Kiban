package gg.saki.kiban.command.data.parameter.impl;

import gg.saki.kiban.command.data.parameter.ParameterAdapter;
import gg.saki.kiban.util.bukkit.ChatUtil;
import gg.saki.kiban.util.bukkit.SoundType;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * @author ROH0N
 */
public class SoundParameterAdapter implements ParameterAdapter<Sound> {

    @Override
    public Sound transform(CommandSender sender, String source) {
        return SoundType.resolve(source)
                .map(SoundType::sound)
                .orElseGet(() -> {
                    ChatUtil.send(sender, "<red>No sound with the name \"" + ChatUtil.escape(source) + "\" found.");
                    return null;
                });
    }

    @Override
    public List<String> tabComplete(Player player, Set<String> flags, String source) {
        String lowerSource = source.toLowerCase(Locale.ROOT);

        return SoundType.names().keySet().stream()
                .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(lowerSource))
                .toList();
    }
}
