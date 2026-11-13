package gg.saki.kiban.command.data.parameter.impl;

import gg.saki.kiban.util.bukkit.ChatUtil;
import gg.saki.kiban.command.data.parameter.ParameterAdapter;
import gg.saki.kiban.util.item.ItemUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author ROH0N
 */
public class ItemStackParameterAdapter implements ParameterAdapter<ItemStack> {

    @Override
    public ItemStack transform(CommandSender sender, String source) {

        ItemStack itemStack = ItemUtil.getByName(source);

        if (itemStack == null) {
            ChatUtil.send(sender, "<red>Item <yellow>" + ChatUtil.escape(source) + " <red>not found.");
            return null;
        }

        return itemStack;
    }

    @Override
    public List<String> tabComplete(Player player, Set<String> flags, String source) {

        if (source.isEmpty()) {
            return new ArrayList<>();
        }

        List<String> materials = ItemUtil.getNames().stream().filter(it -> it.toLowerCase().startsWith(source.toLowerCase())).collect(Collectors.toList());

        if (materials.isEmpty()) {
            return new ArrayList<>();
        }

        if (materials.size() > 80) {
            return materials.subList(0, 80);
        }

        return materials;
    }

}