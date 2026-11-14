package gg.saki.kiban.items.data.item;

import gg.saki.kiban.util.item.ItemBuilder;
import lombok.Data;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ROH0N
 */
@Data
public abstract class Item {

    public ItemStack getItem(Player player) {
        return ItemBuilder.copyOf(this.createItem(player).clone())
                .amount(1)
                .flags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ADDITIONAL_TOOLTIP)
                .build();
    }

    public abstract ItemStack createItem(Player player);
    public abstract void onPlayerInteract(PlayerInteractEvent event);
    public abstract boolean isValid(Player player);

    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
    }

    public List<ItemMetadata> getMetadata() {
        return new ArrayList<>();
    }

    public boolean hasMetadata(ItemMetadata metadata) {
        return this.getMetadata().contains(metadata);
    }

    public boolean isSimilar(Player player, ItemStack itemStack) {
        if (itemStack == null) {
            return false;
        }

        ItemStack created = this.getItem(player);

        if (this.isSkull(itemStack) && this.isSkull(created)) {
            if (itemStack.hasItemMeta() != created.hasItemMeta()) {
                return false;
            }

            if (!itemStack.getItemMeta().getDisplayName().equals(created.getItemMeta().getDisplayName())) {
                return false;
            }

            return true;
        }

        if (itemStack.getItemMeta() == null || created.getItemMeta() == null) {
            return false;
        }

        if (itemStack.hasItemMeta() != created.hasItemMeta()) {
            return false;
        }

        if (itemStack.getItemMeta().getDisplayName() == null || created.getItemMeta().getDisplayName() == null) {
            return false;
        }

        if (!itemStack.getItemMeta().getDisplayName().equals(created.getItemMeta().getDisplayName())) {
            return false;
        }

        if (!Bukkit.getServer().getItemFactory().equals(itemStack.getItemMeta(), created.getItemMeta())) {
            return false;
        }

        return true;
    }

    private boolean isSkull(ItemStack item) {
        if (item == null) {
            return false;
        }

        String name = item.getType().name();

        return name.contains("SKULL") || name.contains("HEAD");
    }
}
