package gg.saki.kiban.menu.item;

import gg.saki.kiban.menu.button.Button;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public abstract class ItemEditorButton<T> extends Button {

    private final T type;

    public ItemEditorButton(T type) {
        this.type = type;
    }

    public T getType() {
        return type;
    }

    public abstract ItemStack getRaw();

    public abstract ItemStack getEditorItem();

    @Override
    @Deprecated
    public ItemStack getItem(Player player) {
        return this.getEditorItem();
    }

}
