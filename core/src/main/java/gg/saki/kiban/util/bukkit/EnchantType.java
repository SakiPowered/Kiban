package gg.saki.kiban.util.bukkit;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author ROH0N
 */
public class EnchantType {

    private static final Map<String, EnchantType> CACHE = new ConcurrentHashMap<>();

    private final Enchantment enchantment;

    private EnchantType(Enchantment enchantment) {
        this.enchantment = enchantment;
    }

    public static EnchantType of(Enchantment enchantment) {
        if (enchantment == null) {
            throw new IllegalArgumentException("enchantment must not be null");
        }

        return new EnchantType(enchantment);
    }

    public static EnchantType of(String id) {
        return resolve(id).orElseThrow(() -> new IllegalArgumentException(
                "Unknown enchantment " + id + " on Minecraft " + ServerVersion.asString()));
    }

    public static Optional<EnchantType> resolve(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }

        EnchantType cached = CACHE.get(id);
        if (cached != null) {
            return Optional.of(cached);
        }

        Optional<EnchantType> resolved = doResolve(id);
        resolved.ifPresent(it -> CACHE.put(id, it));
        return resolved;
    }

    public static Optional<EnchantType> first(String... ids) {
        for (String id : ids) {
            Optional<EnchantType> resolved = resolve(id);
            if (resolved.isPresent()) {
                return resolved;
            }
        }
        return Optional.empty();
    }

    public static EnchantType firstOrThrow(String... ids) {
        return first(ids).orElseThrow(() -> new IllegalArgumentException(
                "None of " + String.join(", ", ids) + " exist on Minecraft " + ServerVersion.asString()));
    }

    public static List<Enchantment> values() {
        return registry().stream().toList();
    }

    public static Registry<Enchantment> registry() {
        return RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT);
    }

    private static Optional<EnchantType> doResolve(String rawId) {
        return byKey(normalize(rawId));
    }

    private static Optional<EnchantType> byKey(String name) {
        NamespacedKey key = NamespacedKey.fromString(name);
        if (key == null) {
            return Optional.empty();
        }

        return Optional.ofNullable(registry().get(key)).map(EnchantType::new);
    }

    private static String normalize(String id) {
        String name = id.trim().toLowerCase(Locale.ROOT).replace(' ', '_').replace('-', '_');
        return name.startsWith(NamespacedKey.MINECRAFT + ":") ? name.substring(NamespacedKey.MINECRAFT.length() + 1) : name;
    }

    public Enchantment enchantment() {
        return this.enchantment;
    }

    public NamespacedKey key() {
        return this.enchantment.getKey();
    }

    public void apply(ItemStack item, int level) {
        item.addUnsafeEnchantment(this.enchantment, level);
    }

    public int levelOn(ItemStack item) {
        return item == null ? 0 : item.getEnchantmentLevel(this.enchantment);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof EnchantType)) {
            return false;
        }

        EnchantType type = (EnchantType) other;

        return this.enchantment.equals(type.enchantment);
    }

    @Override
    public int hashCode() {
        return this.enchantment.hashCode();
    }

    @Override
    public String toString() {
        return "EnchantType(" + this.key() + ")";
    }
}
