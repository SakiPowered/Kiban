package gg.saki.kiban.menu.button;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.menu.MenuModule;
import org.apache.commons.lang.StringUtils;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Objects;
import java.util.function.Predicate;

public abstract class Button {

    final String id = this.getClass().getSimpleName();
    public boolean debug = false;

    public void onClick(Player player, InventoryClickEvent event) {
    }

    public boolean isRefresh(Player player) {
        return false;
    }

    public boolean isAllowedToInteract(Player player) {
        return false;
    }

    public abstract ItemStack getItem(Player player);

    public static final String BAR = "<gray><st>" + StringUtils.repeat(" ", 38) + "</st></gray>";
    public static final Button EMPTY = fromItem(new ItemStack(Material.AIR));

    public static Button fromItem(ItemStack item) {
        return fromItem(item, null);
    }

    public static Button fromItem(ItemStack item, Predicate<InventoryClickEvent> predicate) {
        return new Button() {
            @Override
            public ItemStack getItem(Player player) {
                return item;
            }

            @Override
            public void onClick(Player player, InventoryClickEvent event) {
                if (predicate == null) {
                    return;
                }

                predicate.test(event);
            }
        };
    }

    public void onRefresh() {
    }

    public boolean isRefreshDominant() {
        return false;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Button && Objects.equals(((Button) other).id, this.id);
    }

    public void queueUpdate(Player player) {
        var menu = Kiban.getInstance().getModule(MenuModule.class).getMenuById(player.getUniqueId());

        if (menu != null) {
            menu.setRequiresUpdate(true);
        }
    }

}
