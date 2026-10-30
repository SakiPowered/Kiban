package gg.saki.kiban.menu.item.button;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.menu.button.Button;
import gg.saki.kiban.menu.item.ItemEditorMenu;
import gg.saki.kiban.util.item.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import gg.saki.kiban.util.item.ItemType;

public class ItemToggleButton extends Button {

    private final ItemEditorMenu<?> editor;

    public ItemToggleButton(ItemEditorMenu<?> editor) {
        this.editor = editor;
    }

    @Override
    public ItemStack getItem(Player player) {

        if (this.editor.isEditing()) {
            return ItemBuilder.of(ItemType.firstOrThrow("REDSTONE_TORCH", "REDSTONE_TORCH_ON"))
                    .name("<red><b>Quit Editing Layout")
                    .build();
        }

        return ItemBuilder.of(Material.LEVER)
                .name("<green><b>Start Editing Layout")
                .build();
    }

    @Override
    public void onClick(Player player, InventoryClickEvent event) {
        this.editor.setEditing(!this.editor.isEditing());

        if (this.editor.isEditing()) {
            player.setMetadata("adminoverride", new FixedMetadataValue(Kiban.getInstance(), true));
        } else {
            player.removeMetadata("adminoverride", Kiban.getInstance());
        }

        this.editor.update(player);
    }

    @Override
    public boolean isRefresh(Player player) {
        return true;
    }

}
