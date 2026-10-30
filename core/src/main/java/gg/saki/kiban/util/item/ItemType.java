package gg.saki.kiban.util.item;

import gg.saki.kiban.util.bukkit.LegacyMaterials;
import gg.saki.kiban.util.bukkit.ServerVersion;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class ItemType {

    private static final Map<String, ItemType> CACHE = new ConcurrentHashMap<>();

    private final Material material;
    private final short data;

    private ItemType(Material material, short data) {
        this.material = material;
        this.data = data;
    }

    public static ItemType of(Material material) {
        return of(material, 0);
    }

    public static ItemType of(Material material, int data) {
        if (material == null) throw new IllegalArgumentException("material must not be null");
        return new ItemType(material, (short) data);
    }

    public static ItemType of(String id) {
        return resolve(id).orElseThrow(() -> new IllegalArgumentException(
                "Unknown item type " + id + " on Minecraft " + ServerVersion.asString()));
    }

    public static Optional<ItemType> resolve(String id) {
        if (id == null || id.trim().isEmpty()) return Optional.empty();

        ItemType cached = CACHE.get(id);
        if (cached != null) return Optional.of(cached);

        Optional<ItemType> resolved = doResolve(id);
        resolved.ifPresent(it -> CACHE.put(id, it));
        return resolved;
    }

    public static Optional<ItemType> first(String... ids) {
        for (String id : ids) {
            Optional<ItemType> resolved = resolve(id);
            if (resolved.isPresent()) return resolved;
        }
        return Optional.empty();
    }

    public static ItemType firstOrThrow(String... ids) {
        return first(ids).orElseThrow(() -> new IllegalArgumentException(
                "None of " + String.join(", ", ids) + " exist on Minecraft " + ServerVersion.asString()));
    }

    private static Optional<ItemType> doResolve(String rawId) {
        String id = rawId.trim();

        short data = 0;
        int split = Math.max(id.lastIndexOf(':'), id.lastIndexOf(','));

        if (split > -1 && !id.toLowerCase(Locale.ROOT).startsWith("minecraft:")) {
            String tail = id.substring(split + 1).trim();
            if (isNumeric(tail)) {
                data = Short.parseShort(tail);
                id = id.substring(0, split).trim();
            }
        }

        String name = normalize(id);

        if (isNumeric(name)) {
            Material byId = LegacyMaterials.fromLegacy(Integer.parseInt(name), data);
            if (byId != null) return Optional.of(new ItemType(byId, (short) 0));
            return Optional.empty();
        }

        Material direct = Material.matchMaterial(name);
        if (direct != null) return Optional.of(new ItemType(direct, data));

        Material legacy = LegacyMaterials.fromLegacy(name, data);
        if (legacy != null) return Optional.of(new ItemType(legacy, (short) 0));

        return Optional.empty();
    }

    private static String normalize(String id) {
        String name = id.trim();
        int colon = name.indexOf(':');
        if (colon > -1 && name.substring(0, colon).equalsIgnoreCase("minecraft")) {
            name = name.substring(colon + 1);
        }
        return name.toUpperCase(Locale.ROOT).replace(' ', '_').replace('-', '_');
    }

    private static boolean isNumeric(String value) {
        if (value.isEmpty()) return false;
        for (int i = 0; i < value.length(); i++) {
            if (!Character.isDigit(value.charAt(i))) return false;
        }
        return true;
    }

    public Material material() {
        return this.material;
    }

    public short data() {
        return this.data;
    }

    public ItemStack stack() {
        return this.stack(1);
    }

    @SuppressWarnings("deprecation")
    public ItemStack stack(int amount) {
        int size = Math.max(1, amount);
        return this.data == 0
                ? new ItemStack(this.material, size)
                : new ItemStack(this.material, size, this.data);
    }

    public boolean matches(ItemStack item) {
        return item != null && item.getType() == this.material;
    }

    public String id() {
        return this.data == 0 ? this.material.name() : this.material.name() + ":" + this.data;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ItemType)) return false;
        ItemType that = (ItemType) other;
        return this.data == that.data && this.material == that.material;
    }

    @Override
    public int hashCode() {
        return this.material.hashCode() * 31 + this.data;
    }

    @Override
    public String toString() {
        return "ItemType(" + this.id() + ")";
    }
}
