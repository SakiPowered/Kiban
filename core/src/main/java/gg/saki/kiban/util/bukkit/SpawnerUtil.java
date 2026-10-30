package gg.saki.kiban.util.bukkit;

import gg.saki.kiban.util.entity.EntityUtil;
import gg.saki.kiban.util.item.ItemBuilder;
import lombok.experimental.UtilityClass;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import gg.saki.kiban.util.item.ItemType;

@UtilityClass
public class SpawnerUtil {

    public boolean isSpawner(ItemStack item) {
        return item != null
                && ItemType.firstOrThrow("SPAWNER", "MOB_SPAWNER").material() == item.getType()
                && item.hasItemMeta()
                && item.getItemMeta().hasDisplayName()
                && item.getItemMeta().getLore().size() == 2;
    }

    public ItemStack create(EntityType type) {
        return create(type, 100);
    }

    public ItemStack create(EntityType type, int delay) {
        return ItemBuilder.of(ItemType.firstOrThrow("SPAWNER", "MOB_SPAWNER"))
                .name("<white>" + EntityUtil.getName(type) + " Spawner")
                .lore(
                        "<dark_gray>" + type.name(),
                        "<dark_gray>" + delay
                )
                .build();
    }

}
