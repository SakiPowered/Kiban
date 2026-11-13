package gg.saki.kiban.menu.button.type;

import gg.saki.kiban.menu.button.Button;
import lombok.AllArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.function.Predicate;

/**
 * @author ROH0N
 */
@AllArgsConstructor
public class ItemButton extends Button {

    private final ItemStack item;
    private final Predicate<InventoryClickEvent> predicate;

    public ItemButton(ItemStack item) {
        this(item, null);
    }

    @Override
    public ItemStack getItem(Player player) {
        return this.item;
    }

    @Override
    public void onClick(Player player, InventoryClickEvent event) {
        if (this.predicate == null) {
            return;
        }

        this.predicate.test(event);
    }
}
