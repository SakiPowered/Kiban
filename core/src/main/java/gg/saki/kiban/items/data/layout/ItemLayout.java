package gg.saki.kiban.items.data.layout;

import gg.saki.kiban.items.data.item.Item;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;

import java.util.Map;

/**
 * @author ROH0N
 */
@Data
@RequiredArgsConstructor
public abstract class ItemLayout {

    private final int mainSlot;
    private final GameMode gameMode;

    public abstract Map<Integer, Item> getItems();
    public abstract boolean isValid(Player player);

    public void apply(Player player) {
        player.closeInventory();

        player.setGameMode(this.gameMode);

        player.getInventory().setHeldItemSlot(this.mainSlot);

        for (Map.Entry<Integer, Item> entry : this.getItems().entrySet()) {
            if (entry == null || entry.getValue() == null) {
                continue;
            }

            if (!entry.getValue().isValid(player)) {
                continue;
            }

            player.getInventory().setItem(entry.getKey(), entry.getValue().getItem(player));
        }
    }
}
