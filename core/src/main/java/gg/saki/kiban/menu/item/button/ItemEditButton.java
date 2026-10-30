package gg.saki.kiban.menu.item.button;

import gg.saki.kiban.menu.button.Button;
import gg.saki.kiban.menu.item.ItemEditorButton;
import gg.saki.kiban.menu.item.ItemEditorMenu;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ItemEditButton extends Button {

    private final ItemEditorMenu<?> parent;
    private final ItemEditorButton<?> button;

    public ItemEditButton(ItemEditorMenu<?> parent,ItemEditorButton<?> button) {
        this.parent = parent;
        this.button = button;
    }

    @Override
    public ItemStack getItem(Player player) {
        return this.button.getRaw();
    }

    @Override
    public boolean isAllowedToInteract(Player player) {
        return this.parent.isEditing();
    }

    @Override
    public boolean isRefresh(Player player) {
        return false;
    }

}
