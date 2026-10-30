package gg.saki.kiban.util.bukkit;

import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class EnchantType {

    private static final Map<String, EnchantType> CACHE = new ConcurrentHashMap<>();

    private static final Map<String, String> MODERN_TO_LEGACY = new ConcurrentHashMap<>();

    static {
        MODERN_TO_LEGACY.put("PROTECTION", "PROTECTION_ENVIRONMENTAL");
        MODERN_TO_LEGACY.put("FIRE_PROTECTION", "PROTECTION_FIRE");
        MODERN_TO_LEGACY.put("FEATHER_FALLING", "PROTECTION_FALL");
        MODERN_TO_LEGACY.put("BLAST_PROTECTION", "PROTECTION_EXPLOSIONS");
        MODERN_TO_LEGACY.put("PROJECTILE_PROTECTION", "PROTECTION_PROJECTILE");
        MODERN_TO_LEGACY.put("RESPIRATION", "OXYGEN");
        MODERN_TO_LEGACY.put("AQUA_AFFINITY", "WATER_WORKER");
        MODERN_TO_LEGACY.put("SHARPNESS", "DAMAGE_ALL");
        MODERN_TO_LEGACY.put("SMITE", "DAMAGE_UNDEAD");
        MODERN_TO_LEGACY.put("BANE_OF_ARTHROPODS", "DAMAGE_ARTHROPODS");
        MODERN_TO_LEGACY.put("LOOTING", "LOOT_BONUS_MOBS");
        MODERN_TO_LEGACY.put("EFFICIENCY", "DIG_SPEED");
        MODERN_TO_LEGACY.put("UNBREAKING", "DURABILITY");
        MODERN_TO_LEGACY.put("FORTUNE", "LOOT_BONUS_BLOCKS");
        MODERN_TO_LEGACY.put("POWER", "ARROW_DAMAGE");
        MODERN_TO_LEGACY.put("PUNCH", "ARROW_KNOCKBACK");
        MODERN_TO_LEGACY.put("FLAME", "ARROW_FIRE");
        MODERN_TO_LEGACY.put("INFINITY", "ARROW_INFINITE");
        MODERN_TO_LEGACY.put("LUCK_OF_THE_SEA", "LUCK");
        MODERN_TO_LEGACY.put("SWEEPING_EDGE", "SWEEPING");
    }

    private final Enchantment enchantment;

    private EnchantType(Enchantment enchantment) {
        this.enchantment = enchantment;
    }

    public static EnchantType of(Enchantment enchantment) {
        if (enchantment == null) throw new IllegalArgumentException("enchantment must not be null");
        return new EnchantType(enchantment);
    }

    public static EnchantType of(String id) {
        return resolve(id).orElseThrow(() -> new IllegalArgumentException(
                "Unknown enchantment " + id + " on Minecraft " + ServerVersion.asString()));
    }

    public static Optional<EnchantType> resolve(String id) {
        if (id == null || id.trim().isEmpty()) return Optional.empty();

        EnchantType cached = CACHE.get(id);
        if (cached != null) return Optional.of(cached);

        Optional<EnchantType> resolved = doResolve(id);
        resolved.ifPresent(it -> CACHE.put(id, it));
        return resolved;
    }

    public static Optional<EnchantType> first(String... ids) {
        for (String id : ids) {
            Optional<EnchantType> resolved = resolve(id);
            if (resolved.isPresent()) return resolved;
        }
        return Optional.empty();
    }

    public static EnchantType firstOrThrow(String... ids) {
        return first(ids).orElseThrow(() -> new IllegalArgumentException(
                "None of " + String.join(", ", ids) + " exist on Minecraft " + ServerVersion.asString()));
    }

    @SuppressWarnings("deprecation")
    private static Optional<EnchantType> doResolve(String rawId) {
        String name = normalize(rawId);

        Enchantment direct = Enchantment.getByName(name);
        if (direct != null) return Optional.of(new EnchantType(direct));

        Optional<EnchantType> byKey = byNamespacedKey(name);
        if (byKey.isPresent()) return byKey;

        String legacy = MODERN_TO_LEGACY.get(name);
        if (legacy != null) {
            Enchantment viaLegacy = Enchantment.getByName(legacy);
            if (viaLegacy != null) return Optional.of(new EnchantType(viaLegacy));
        }
        for (Map.Entry<String, String> entry : MODERN_TO_LEGACY.entrySet()) {
            if (!entry.getValue().equals(name)) continue;

            Enchantment viaModern = Enchantment.getByName(entry.getKey());
            if (viaModern != null) return Optional.of(new EnchantType(viaModern));

            Optional<EnchantType> viaModernKey = byNamespacedKey(entry.getKey());
            if (viaModernKey.isPresent()) return viaModernKey;
        }

        return Optional.empty();
    }

    private static Optional<EnchantType> byNamespacedKey(String name) {
        Enchantment byKey = Enchantment.getByKey(NamespacedKey.minecraft(name.toLowerCase(Locale.ROOT)));
        return Optional.ofNullable(byKey).map(EnchantType::new);
    }

    private static String normalize(String id) {
        String name = id.trim();
        int colon = name.indexOf(':');
        if (colon > -1 && name.substring(0, colon).equalsIgnoreCase("minecraft")) {
            name = name.substring(colon + 1);
        }
        return name.toUpperCase(Locale.ROOT).replace(' ', '_').replace('-', '_');
    }

    public Enchantment enchantment() {
        return this.enchantment;
    }

    public void apply(ItemStack item, int level) {
        item.addUnsafeEnchantment(this.enchantment, level);
    }

    public int levelOn(ItemStack item) {
        return item == null ? 0 : item.getEnchantmentLevel(this.enchantment);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof EnchantType)) return false;
        return this.enchantment.equals(((EnchantType) other).enchantment);
    }

    @Override
    public int hashCode() {
        return this.enchantment.hashCode();
    }

    @Override
    public String toString() {
        return "EnchantType(" + this.enchantment.getName() + ")";
    }
}
