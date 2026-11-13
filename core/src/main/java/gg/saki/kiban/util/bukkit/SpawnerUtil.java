package gg.saki.kiban.util.bukkit;

import gg.saki.kiban.util.entity.EntityUtil;
import gg.saki.kiban.util.item.ItemBuilder;
import lombok.experimental.UtilityClass;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;

/**
 * @author ROH0N
 */
@UtilityClass
public class SpawnerUtil {

    public boolean isSpawner(ItemStack item) {
        return item != null
                && Material.SPAWNER == item.getType()
                && item.hasItemMeta()
                && item.getItemMeta().hasDisplayName()
                && item.getItemMeta().getLore().size() == 2;
    }

    public ItemStack create(EntityType type) {
        return create(type, 100);
    }

    public ItemStack create(EntityType type, int delay) {
        return ItemBuilder.of(Material.SPAWNER)
                .name("<white>" + EntityUtil.getName(type) + " Spawner")
                .lore(
                        "<dark_gray>" + type.name(),
                        "<dark_gray>" + delay
                )
                .build();
    }

}
