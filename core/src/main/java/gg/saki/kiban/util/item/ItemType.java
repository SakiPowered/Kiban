package gg.saki.kiban.util.item;

import gg.saki.kiban.util.bukkit.ServerVersion;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author ROH0N
 */
public class ItemType {

    private static final Map<String, ItemType> CACHE = new ConcurrentHashMap<>();

    private final Material material;

    private ItemType(Material material) {
        this.material = material;
    }

    public static ItemType of(Material material) {
        if (material == null) {
            throw new IllegalArgumentException("material must not be null");
        }

        return new ItemType(material);
    }

    public static ItemType of(String id) {
        return resolve(id).orElseThrow(() -> new IllegalArgumentException(
                "Unknown item type " + id + " on Minecraft " + ServerVersion.asString()));
    }

    public static Optional<ItemType> resolve(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }

        return Optional.ofNullable(CACHE.computeIfAbsent(id, key -> {
            Material material = Material.matchMaterial(key.trim().replace(' ', '_').replace('-', '_'));

            return material == null ? null : new ItemType(material);
        }));
    }

    public static Optional<ItemType> first(String... ids) {
        for (String id : ids) {
            Optional<ItemType> resolved = resolve(id);

            if (resolved.isPresent()) {
                return resolved;
            }
        }

        return Optional.empty();
    }

    public static ItemType firstOrThrow(String... ids) {
        return first(ids).orElseThrow(() -> new IllegalArgumentException(
                "None of " + String.join(", ", ids) + " exist on Minecraft " + ServerVersion.asString()));
    }

    public Material material() {
        return this.material;
    }

    public ItemStack stack() {
        return this.stack(1);
    }

    public ItemStack stack(int amount) {
        return new ItemStack(this.material, Math.max(1, amount));
    }

    public boolean matches(ItemStack item) {
        return item != null && item.getType() == this.material;
    }

    public String id() {
        return this.material.getKey().toString();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof ItemType)) {
            return false;
        }

        ItemType type = (ItemType) other;

        return this.material == type.material;
    }

    @Override
    public int hashCode() {
        return this.material.hashCode();
    }

    @Override
    public String toString() {
        return "ItemType(" + this.id() + ")";
    }
}
