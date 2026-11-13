package gg.saki.kiban.util.entity;

import lombok.experimental.UtilityClass;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionType;

import java.util.Arrays;

/**
 * @author ROH0N
 */
@UtilityClass
public class InventoryUtil {

    public int getAvailableSlots(Inventory inventory) {
        return (int) Arrays.stream(inventory.getContents()).filter(it -> it == null || it.getType() == Material.AIR).count();
    }

    public void addItem(Player player, ItemStack item) {
        addItem(player, new ItemStack[]{item});
    }

    public void addItem(Player player, ItemStack[] array) {

        if (getAvailableSlots(player.getInventory()) > array.length) {
            player.getInventory().addItem(array);
            return;
        }

        int j = 0;

        for (int i = 0; i < player.getInventory().getSize(); i++) {

            if (j >= array.length) {
                break;
            }

            ItemStack slot = player.getInventory().getItem(i);

            if (slot == null || slot.getType() != Material.POTION) {
                continue;
            }

            if (!(slot.getItemMeta() instanceof PotionMeta)) {
                continue;
            }

            if (((PotionMeta) slot.getItemMeta()).getBasePotionType() != PotionType.HEALING) {
                continue;
            }

            player.getInventory().setItem(i, array[j++]);
        }

    }

}
