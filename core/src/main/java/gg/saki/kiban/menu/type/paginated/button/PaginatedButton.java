package gg.saki.kiban.menu.type.paginated.button;

import gg.saki.kiban.menu.button.Button;
import gg.saki.kiban.menu.type.paginated.PaginatedMenu;
import gg.saki.kiban.util.item.ItemBuilder;
import lombok.Data;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Objects;

/**
 * @author ROH0N
 */
@Data
public class PaginatedButton extends Button {

    private final int increment;
    private final PaginatedMenu parent;
    private final String symbol;

    public PaginatedButton(int increment, PaginatedMenu parent) {
        this.increment = increment;
        this.parent = parent;
        this.symbol = this.increment > 0 ? "⇾" : "⇽";
    }

    @Override
    public ItemStack getItem(Player player) {

        ItemBuilder builder = ItemBuilder.of(Material.AIR);

        if (this.parent.getPage() == 1 && this.increment == -1) {
            builder.name("<gray>First page");
            builder.carpet(DyeColor.GRAY);
        } else if (this.parent.getPage() == this.parent.getPages() && this.increment == 1) {
            builder.name("<gray>Last page");
            builder.carpet(DyeColor.GRAY);
            builder.lore(new ArrayList<>(Collections.singletonList("<yellow>No more pages")));
        } else {
            builder.name("<gray>Page #" + (this.parent.getPage() + this.increment));
            builder.carpet(DyeColor.BLUE);
            builder.lore(new ArrayList<>(Collections.singletonList("<yellow>Click to jump pages")));
        }

        return builder.build();
    }

    @Override
    public void onClick(Player player, InventoryClickEvent event) {

        if (this.increment < 0 && this.parent.getPage() == 1) {
            return;
        }

        if (this.increment > 0 && this.parent.getPage() == this.parent.getPages()) {
            return;
        }

        this.parent.setPage(this.parent.getPage() + this.increment, player);
        this.queueUpdate(player);
    }

    @Override
    public boolean isRefresh(Player player) {
        return true;
    }

    @Override
    public boolean isRefreshDominant() {
        return true;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof PaginatedButton &&
                Objects.equals(((PaginatedButton) other).parent, this.parent) &&
                ((PaginatedButton) other).parent.getPage() == this.parent.getPage();
    }

}
