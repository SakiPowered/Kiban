package gg.saki.kiban.command.data.parameter.impl;

import gg.saki.kiban.command.data.parameter.ParameterAdapter;
import gg.saki.kiban.util.bukkit.ChatUtil;
import gg.saki.kiban.util.bukkit.EffectType;
import gg.saki.kiban.util.bukkit.PotionUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;

import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * @author ROH0N
 */
public class PotionEffectTypeParameterAdapter implements ParameterAdapter<PotionEffectType> {

    @Override
    public PotionEffectType transform(CommandSender sender, String source) {
        PotionEffectType type = PotionUtil.getByName(source);

        if (type == null) {
            ChatUtil.send(sender, "<red>No potion effect type with the name \"" + ChatUtil.escape(source) + "\" found.");
            return null;
        }

        return type;
    }

    @Override
    public List<String> tabComplete(Player player, Set<String> flags, String source) {
        String lowerSource = source.toLowerCase(Locale.ROOT);

        return EffectType.values().stream()
                .map(type -> PotionUtil.getName(type).toLowerCase(Locale.ROOT).replace("'", "").replace(" ", "_"))
                .filter(name -> name.startsWith(lowerSource))
                .toList();
    }
}
