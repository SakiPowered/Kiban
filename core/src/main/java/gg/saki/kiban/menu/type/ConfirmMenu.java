package gg.saki.kiban.menu.type;

import gg.saki.kiban.menu.Menu;
import gg.saki.kiban.menu.button.Button;
import gg.saki.kiban.util.item.ItemBuilder;
import lombok.Data;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;

public abstract class ConfirmMenu extends Menu {

    private final String title;
    private final Predicate<Boolean> predicate;
    private final Menu backup;

    public ConfirmMenu(String title, Predicate<Boolean> predicate, Menu backup) {
        this.title = title;
        this.predicate = predicate;
        this.backup = backup;
    }

    public ConfirmMenu(String title, Predicate<Boolean> predicate) {
        this(title, predicate, null);
    }

    @Override
    public String getTitle(Player player) {
        return this.title;
    }

    @Override
    public int getSize(Player player, Map<Integer, Button> buttons) {
        return 5 * 9;
    }

    @Override
    public HashMap<Integer, Button> getButtons(Player player) {
        HashMap<Integer, Button> toReturn = new HashMap<>();

        for (Map.Entry<Integer, Boolean> entry : CONFIRM_SLOTS.entrySet()) {
            if (this.backup == null) {
                throw new NullPointerException("Backup menu cannot be null when generating buttons for ConfirmMenu");
            }
            toReturn.put(entry.getKey(), new ConfirmButton(entry.getValue(), this.predicate, this.backup));
        }

        return toReturn;
    }

    @Override
    public boolean isFill(Player player, Map<Integer, Button> buttons) {
        return true;
    }

    public static class ConfirmButton extends Button {

        private final boolean confirm;
        private final Predicate<Boolean> predicate;
        private final Menu backup;

        public ConfirmButton(boolean confirm, Predicate<Boolean> predicate, Menu backup) {
            this.confirm = confirm;
            this.predicate = predicate;
            this.backup = backup;
        }

        @Override
        public ItemStack getItem(Player player) {
            return ItemBuilder.of(Material.AIR)
                    .wool(this.confirm ? DyeColor.LIME : DyeColor.RED)
                    .name(this.confirm ? "<green>Confirm" : "<red>Cancel")
                    .build();
        }

        @Override
        public void onClick(Player player, InventoryClickEvent event) {
            if (this.backup == null) {
                player.closeInventory();
            } else {
                this.backup.open(player);
            }

            if (this.confirm) {
                this.predicate.test(this.confirm);
            }
        }
    }

    public static final HashMap<Integer, Boolean> CONFIRM_SLOTS = new HashMap<Integer, Boolean>() {{
        put(10, true); put(11, true); put(12, true);
        put(19, true); put(20, true); put(21, true);
        put(28, true); put(29, true); put(30, true);

        put(14, false); put(15, false); put(16, false);
        put(23, false); put(24, false); put(25, false);
        put(32, false); put(33, false); put(34, false);
    }};

}
