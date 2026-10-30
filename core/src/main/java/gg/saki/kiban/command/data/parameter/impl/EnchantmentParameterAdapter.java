package gg.saki.kiban.command.data.parameter.impl;

import gg.saki.kiban.command.data.parameter.ParameterAdapter;
import gg.saki.kiban.util.bukkit.EnchantUtil;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public final class EnchantmentParameterAdapter implements ParameterAdapter<Enchantment> {

    private final String IN_HAND_FLAG = "ITEM_IN_HAND";

    @Override
    public Enchantment transform(CommandSender sender, String source) {

        Enchantment enchantment = EnchantUtil.getByName(source);

        if (enchantment == null) {
            sender.sendMessage(ChatColor.RED + "No enchant with the name \"" + source + "\" found.");
            return null;
        }

        return enchantment;
    }

    @Override
    public List<String> tabComplete(Player player, Set<String> flags, String source) {
        String lowerSource = source.toLowerCase();

        if (flags.contains(IN_HAND_FLAG)) {
            if (player.getItemInHand() == null) {
                return Collections.emptyList();
            }

            return Arrays.stream(Enchantment.values())
                    .filter(it -> it.canEnchantItem(player.getItemInHand()))
                    .flatMap(it -> Arrays.stream(EnchantUtil.getAliasesByEnchant(it)).map(String::toLowerCase))
                    .filter(it -> it.startsWith(lowerSource))
                    .collect(Collectors.toList());
        }

        return Arrays.stream(Enchantment.values())
                .flatMap(it -> Arrays.stream(EnchantUtil.getAliasesByEnchant(it)).map(String::toLowerCase))
                .filter(it -> it.startsWith(lowerSource))
                .collect(Collectors.toList());
    }


}
