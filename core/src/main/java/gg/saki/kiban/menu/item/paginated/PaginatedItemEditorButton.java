package gg.saki.kiban.menu.item.paginated;

import gg.saki.kiban.menu.button.Button;
import gg.saki.kiban.util.item.ItemBuilder;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;

public class PaginatedItemEditorButton extends Button {

    private final int page;
    private final int increment;
    private final PaginatedItemEditorMenu<?> menu;

    public PaginatedItemEditorButton(int page, int increment, PaginatedItemEditorMenu<?> menu) {
        this.page = page;
        this.increment = increment;
        this.menu = menu;
    }

    @Override
    public ItemStack getItem(Player player) {
        return ItemBuilder.of(Material.AIR)
                .carpet(DyeColor.BLUE)
                .name("<gray>Page #" + (this.page + this.increment))
                .lore(new ArrayList<>(Arrays.asList("<yellow>Click to jump pages")))
                .build();
    }

    @Override
    public void onClick(Player player, InventoryClickEvent event) {

        if (this.increment < 0 && this.page == 1) {
            return;
        }

        this.menu.setPage(this.page + this.increment, player);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof PaginatedItemEditorButton && ((PaginatedItemEditorButton) other).page == this.page;
    }

}
