package gg.saki.kiban.util.bukkit;

import org.bukkit.entity.LivingEntity;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class EffectType {

    private static final Map<String, EffectType> CACHE = new ConcurrentHashMap<>();

    private static final Map<String, String> MODERN_TO_LEGACY = new ConcurrentHashMap<>();

    static {
        MODERN_TO_LEGACY.put("SLOWNESS", "SLOW");
        MODERN_TO_LEGACY.put("HASTE", "FAST_DIGGING");
        MODERN_TO_LEGACY.put("MINING_FATIGUE", "SLOW_DIGGING");
        MODERN_TO_LEGACY.put("STRENGTH", "INCREASE_DAMAGE");
        MODERN_TO_LEGACY.put("INSTANT_HEALTH", "HEAL");
        MODERN_TO_LEGACY.put("INSTANT_DAMAGE", "HARM");
        MODERN_TO_LEGACY.put("JUMP_BOOST", "JUMP");
        MODERN_TO_LEGACY.put("NAUSEA", "CONFUSION");
        MODERN_TO_LEGACY.put("RESISTANCE", "DAMAGE_RESISTANCE");
        MODERN_TO_LEGACY.put("UNLUCK", "BAD_LUCK");
    }

    private final PotionEffectType type;

    private EffectType(PotionEffectType type) {
        this.type = type;
    }

    public static EffectType of(PotionEffectType type) {
        if (type == null) throw new IllegalArgumentException("type must not be null");
        return new EffectType(type);
    }

    public static EffectType of(String id) {
        return resolve(id).orElseThrow(() -> new IllegalArgumentException(
                "Unknown potion effect " + id + " on Minecraft " + ServerVersion.asString()));
    }

    public static Optional<EffectType> resolve(String id) {
        if (id == null || id.trim().isEmpty()) return Optional.empty();

        EffectType cached = CACHE.get(id);
        if (cached != null) return Optional.of(cached);

        Optional<EffectType> resolved = doResolve(id);
        resolved.ifPresent(it -> CACHE.put(id, it));
        return resolved;
    }

    public static Optional<EffectType> first(String... ids) {
        for (String id : ids) {
            Optional<EffectType> resolved = resolve(id);
            if (resolved.isPresent()) return resolved;
        }
        return Optional.empty();
    }

    public static EffectType firstOrThrow(String... ids) {
        return first(ids).orElseThrow(() -> new IllegalArgumentException(
                "None of " + String.join(", ", ids) + " exist on Minecraft " + ServerVersion.asString()));
    }

    @SuppressWarnings("deprecation")
    private static Optional<EffectType> doResolve(String rawId) {
        String name = normalize(rawId);

        PotionEffectType direct = PotionEffectType.getByName(name);
        if (direct != null) return Optional.of(new EffectType(direct));

        String legacy = MODERN_TO_LEGACY.get(name);
        if (legacy != null) {
            PotionEffectType viaLegacy = PotionEffectType.getByName(legacy);
            if (viaLegacy != null) return Optional.of(new EffectType(viaLegacy));
        }

        for (Map.Entry<String, String> entry : MODERN_TO_LEGACY.entrySet()) {
            if (!entry.getValue().equals(name)) continue;

            PotionEffectType viaModern = PotionEffectType.getByName(entry.getKey());
            if (viaModern != null) return Optional.of(new EffectType(viaModern));
        }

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

    public PotionEffectType type() {
        return this.type;
    }

    public PotionEffect effect(int duration, int amplifier) {
        return new PotionEffect(this.type, duration, amplifier);
    }

    public boolean isOn(LivingEntity entity) {
        return entity != null && entity.hasPotionEffect(this.type);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof EffectType)) return false;
        return this.type.equals(((EffectType) other).type);
    }

    @Override
    public int hashCode() {
        return this.type.hashCode();
    }

    @Override
    public String toString() {
        return "EffectType(" + this.type.getName() + ")";
    }
}
