package gg.saki.kiban.command.data.parameter.impl;

import gg.saki.kiban.command.data.parameter.ParameterAdapter;
import gg.saki.kiban.util.bukkit.ChatUtil;
import gg.saki.kiban.util.bukkit.EnchantType;
import gg.saki.kiban.util.bukkit.EnchantUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * @author ROH0N
 */
public class EnchantmentParameterAdapter implements ParameterAdapter<Enchantment> {

    private final String IN_HAND_FLAG = "ITEM_IN_HAND";

    @Override
    public Enchantment transform(CommandSender sender, String source) {

        Enchantment enchantment = EnchantUtil.getByName(source);

        if (enchantment == null) {
            ChatUtil.send(sender, "<red>No enchant with the name \"" + ChatUtil.escape(source) + "\" found.");
            return null;
        }

        return enchantment;
    }

    @Override
    public List<String> tabComplete(Player player, Set<String> flags, String source) {
        String lowerSource = source.toLowerCase(Locale.ROOT);
        ItemStack hand = player.getInventory().getItemInMainHand();
        boolean inHand = flags.contains(IN_HAND_FLAG);

        return EnchantType.values().stream()
                .filter(it -> !inHand || (!hand.getType().isAir() && it.canEnchantItem(hand)))
                .flatMap(it -> Arrays.stream(EnchantUtil.getAliasesByEnchant(it)).map(alias -> alias.toLowerCase(Locale.ROOT)))
                .filter(it -> it.startsWith(lowerSource))
                .toList();
    }
}
