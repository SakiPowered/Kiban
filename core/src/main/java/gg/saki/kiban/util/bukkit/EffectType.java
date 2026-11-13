package gg.saki.kiban.util.bukkit;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.entity.LivingEntity;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author ROH0N
 */
public class EffectType {

    private static final Map<String, EffectType> CACHE = new ConcurrentHashMap<>();

    private final PotionEffectType type;

    private EffectType(PotionEffectType type) {
        this.type = type;
    }

    public static EffectType of(PotionEffectType type) {
        if (type == null) {
            throw new IllegalArgumentException("type must not be null");
        }

        return new EffectType(type);
    }

    public static EffectType of(String id) {
        return resolve(id).orElseThrow(() -> new IllegalArgumentException(
                "Unknown potion effect " + id + " on Minecraft " + ServerVersion.asString()));
    }

    public static Optional<EffectType> resolve(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }

        EffectType cached = CACHE.get(id);
        if (cached != null) {
            return Optional.of(cached);
        }

        Optional<EffectType> resolved = doResolve(id);
        resolved.ifPresent(it -> CACHE.put(id, it));
        return resolved;
    }

    public static Optional<EffectType> first(String... ids) {
        for (String id : ids) {
            Optional<EffectType> resolved = resolve(id);
            if (resolved.isPresent()) {
                return resolved;
            }
        }
        return Optional.empty();
    }

    public static EffectType firstOrThrow(String... ids) {
        return first(ids).orElseThrow(() -> new IllegalArgumentException(
                "None of " + String.join(", ", ids) + " exist on Minecraft " + ServerVersion.asString()));
    }

    public static List<PotionEffectType> values() {
        return Registry.EFFECT.stream().toList();
    }

    private static Optional<EffectType> doResolve(String rawId) {
        return byKey(normalize(rawId));
    }

    private static Optional<EffectType> byKey(String name) {
        NamespacedKey key = NamespacedKey.fromString(name);
        if (key == null) {
            return Optional.empty();
        }

        return Optional.ofNullable(Registry.EFFECT.get(key)).map(EffectType::new);
    }

    private static String normalize(String id) {
        String name = id.trim().toLowerCase(Locale.ROOT).replace(' ', '_').replace('-', '_');
        return name.startsWith(NamespacedKey.MINECRAFT + ":") ? name.substring(NamespacedKey.MINECRAFT.length() + 1) : name;
    }

    public PotionEffectType type() {
        return this.type;
    }

    public NamespacedKey key() {
        return this.type.getKey();
    }

    public PotionEffect effect(int duration, int amplifier) {
        return new PotionEffect(this.type, duration, amplifier);
    }

    public boolean isOn(LivingEntity entity) {
        return entity != null && entity.hasPotionEffect(this.type);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof EffectType)) {
            return false;
        }

        EffectType effectType = (EffectType) other;

        return this.type.equals(effectType.type);
    }

    @Override
    public int hashCode() {
        return this.type.hashCode();
    }

    @Override
    public String toString() {
        return "EffectType(" + this.key() + ")";
    }
}
