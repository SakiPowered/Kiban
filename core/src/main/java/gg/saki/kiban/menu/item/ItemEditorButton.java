package gg.saki.kiban.menu.item;

import gg.saki.kiban.menu.button.Button;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * @author ROH0N
 */
@Getter
@AllArgsConstructor
public abstract class ItemEditorButton<T> extends Button {

    private final T type;

    public abstract ItemStack getRaw();

    public abstract ItemStack getEditorItem();

    @Override
    @Deprecated
    public ItemStack getItem(Player player) {
        return this.getEditorItem();
    }

}
