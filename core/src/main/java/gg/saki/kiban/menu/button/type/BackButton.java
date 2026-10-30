package gg.saki.kiban.menu.button.type;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.menu.Menu;
import gg.saki.kiban.menu.MenuModule;
import gg.saki.kiban.menu.button.Button;
import gg.saki.kiban.menu.type.paginated.PaginatedMenu;
import gg.saki.kiban.util.item.ItemBuilder;
import lombok.AllArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import gg.saki.kiban.util.item.ItemType;

@AllArgsConstructor
public class BackButton extends Button {

    private Menu menu;

    @Override
    public ItemStack getItem(Player player) {
        return ItemBuilder.of(ItemType.firstOrThrow("RED_BED", "BED"))
                .name("<red><b>Back")
                .lore("<gray>Click here to go back.").build();
    }

    @Override
    public void onClick(Player player, InventoryClickEvent event) {
        Kiban.getInstance().getModule(MenuModule.class).getMenuById(player.getUniqueId()).onClose(player);

        if (this.menu instanceof PaginatedMenu) {
            ((PaginatedMenu) this.menu).open(player, ((PaginatedMenu) this.menu).getPage());
        } else {
            this.menu.open(player);
        }
    }
}