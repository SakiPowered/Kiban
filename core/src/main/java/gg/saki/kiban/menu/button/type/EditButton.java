package gg.saki.kiban.menu.button.type;

import gg.saki.kiban.menu.button.Button;
import gg.saki.kiban.util.player.prompt.EzPrompt;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.function.BiPredicate;

/**
 * @author ROH0N
 */
@RequiredArgsConstructor
public abstract class EditButton<T> extends Button {

    private final T t;
    private final String trait;
    private final ItemStack itemStack;
    private final BiPredicate<T, ClickType> predicate;

    public EzPrompt<?> prompt = null;

    public EditButton(T t, String trait, ItemStack itemStack, BiPredicate<T, ClickType> predicate, EzPrompt<?> prompt) {
        this(t, trait, itemStack, predicate);
        this.prompt = prompt;
    }

    @Override
    public ItemStack getItem(Player player) {
        return this.itemStack;
    }

    @Override
    public void onClick(Player player, InventoryClickEvent event) {
        if (!this.predicate.test(this.t, event.getClick()) && this.prompt != null) {
            this.prompt.start(player);
        }
    }
}
