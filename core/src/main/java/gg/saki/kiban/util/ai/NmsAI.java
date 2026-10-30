package gg.saki.kiban.util.ai;

import com.mojang.authlib.GameProfile;
import gg.saki.kiban.util.item.Item;
import gg.saki.kiban.util.Pair;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import java.util.List;
import java.util.UUID;

public interface NmsAI {

    int getLatency(Player player);
    int getProtocolVersion(Player player);

    default Pair<String, Item> loadItem(String line) {
        String[] it = line.split(",");
        return new Pair<>(it[0], new Item(Material.getMaterial(it[1]), Short.parseShort(it[2])));
    }

    Player loadOfflinePlayerData(UUID uuid, String username);

    String getName(ItemStack item);
    String getInventoryName(Inventory inventory);

    int getWorldData(World world, int x, int y, int z);

    String getSkullTexture(ItemStack item);
    ItemStack setSkullTexture(ItemStack item, String texture);

    boolean isActive(Entity entity);
    boolean isMobSpawner(Entity entity);
    void setMobSpawner(Entity entity, boolean spawner);

    int getWindowId(Player player);
    int getContainerCounter(Player player);

    void openInventory(Player player, Inventory inventory, boolean fireEvent);

    void updateInventory(Player player);
    void updateInventoryWithoutEvent(Player player, Inventory inventory);

    void breakBlock(Player player, int x, int y, int z);
    void enderTeleportTo(Player entity, Player target);
    void setBlockInNativeWorld(World world, int x, int y, int z, int blockId, int data, boolean applyPhysics);

    <T> T getItemMetadata(ItemStack item, String key, Class<T> clazz);

    boolean hasItemMetadata(ItemStack item, String key);
    ItemStack setItemMetadata(ItemStack item, Pair<String, Object>... pair);

    int rebindActiveInventory(Player player, Inventory inventory, List<ItemStack> contents);

    default ItemStack applyGlowEffect(ItemStack item) {
        return item;
    }

    default void applyTeamStyling(org.bukkit.scoreboard.Team team, String prefix, String suffix) {
        try { team.setPrefix(prefix); } catch (Throwable ignored) {}
        try { team.setSuffix(suffix); } catch (Throwable ignored) {}
    }

    default void hideScoreNumbers(org.bukkit.scoreboard.Objective objective) {
    }

}
