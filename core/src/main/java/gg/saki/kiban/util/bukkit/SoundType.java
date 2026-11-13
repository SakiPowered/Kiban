package gg.saki.kiban.util.bukkit;

import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author ROH0N
 */
public class SoundType {

    private static final Map<String, SoundType> CACHE = new ConcurrentHashMap<>();

    private static final Map<String, Sound> BY_NAME = indexByName();

    private final Sound sound;

    private SoundType(Sound sound) {
        this.sound = sound;
    }

    public static SoundType of(Sound sound) {
        if (sound == null) {
            throw new IllegalArgumentException("sound must not be null");
        }

        return new SoundType(sound);
    }

    public static SoundType of(String id) {
        return resolve(id).orElseThrow(() -> new IllegalArgumentException(
                "Unknown sound " + id + " on Minecraft " + ServerVersion.asString()));
    }

    public static Optional<SoundType> resolve(String id) {
        if (id == null || id.trim().isEmpty()) {
            return Optional.empty();
        }

        SoundType cached = CACHE.get(id);
        if (cached != null) {
            return Optional.of(cached);
        }

        Optional<SoundType> resolved = doResolve(id);
        resolved.ifPresent(it -> CACHE.put(id, it));
        return resolved;
    }

    public static Optional<SoundType> first(String... ids) {
        for (String id : ids) {
            Optional<SoundType> resolved = resolve(id);
            if (resolved.isPresent()) {
                return resolved;
            }
        }
        return Optional.empty();
    }

    public static SoundType firstOrThrow(String... ids) {
        return first(ids).orElseThrow(() -> new IllegalArgumentException(
                "None of " + String.join(", ", ids) + " exist on Minecraft " + ServerVersion.asString()));
    }

    public static Map<String, Sound> names() {
        return Collections.unmodifiableMap(BY_NAME);
    }

    private static Optional<SoundType> doResolve(String rawId) {
        String id = rawId.trim().toLowerCase(Locale.ROOT);

        NamespacedKey key = NamespacedKey.fromString(id);
        Sound byKey = key == null ? null : Registry.SOUNDS.get(key);
        if (byKey != null) {
            return Optional.of(new SoundType(byKey));
        }

        return Optional.ofNullable(BY_NAME.get(normalize(id))).map(SoundType::new);
    }

    private static String normalize(String id) {
        String name = id.startsWith(NamespacedKey.MINECRAFT + ":") ? id.substring(NamespacedKey.MINECRAFT.length() + 1) : id;
        return name.toUpperCase(Locale.ROOT).replace(' ', '_').replace('-', '_').replace('.', '_');
    }

    private static Map<String, Sound> indexByName() {
        Map<String, Sound> sounds = new HashMap<>();

        for (Field field : Sound.class.getFields()) {
            if (!Modifier.isStatic(field.getModifiers()) || field.getType() != Sound.class) {
                continue;
            }

            try {
                sounds.put(field.getName(), (Sound) field.get(null));
            } catch (IllegalAccessException ignored) {
            }
        }

        return sounds;
    }

    public Sound sound() {
        return this.sound;
    }

    public void play(Player player) {
        this.play(player, 1.0F, 1.0F);
    }

    public void play(Player player, float volume, float pitch) {
        if (player == null) {
            return;
        }

        player.playSound(player.getLocation(), this.sound, volume, pitch);
    }

    public void playAt(Location location, float volume, float pitch) {
        if (location == null || location.getWorld() == null) {
            return;
        }

        location.getWorld().playSound(location, this.sound, volume, pitch);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof SoundType)) {
            return false;
        }

        return this.sound.equals(((SoundType) other).sound);
    }

    @Override
    public int hashCode() {
        return this.sound.hashCode();
    }

    @Override
    public String toString() {
        return "SoundType(" + this.sound + ")";
    }
}
