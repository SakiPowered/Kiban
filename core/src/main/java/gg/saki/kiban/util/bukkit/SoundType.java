package gg.saki.kiban.util.bukkit;

import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class SoundType {

    private static final Map<String, SoundType> CACHE = new ConcurrentHashMap<>();

    private final Sound sound;

    private SoundType(Sound sound) {
        this.sound = sound;
    }

    public static SoundType of(Sound sound) {
        if (sound == null) throw new IllegalArgumentException("sound must not be null");
        return new SoundType(sound);
    }

    public static SoundType of(String id) {
        return resolve(id).orElseThrow(() -> new IllegalArgumentException(
                "Unknown sound " + id + " on Minecraft " + ServerVersion.asString()));
    }

    public static Optional<SoundType> resolve(String id) {
        if (id == null || id.trim().isEmpty()) return Optional.empty();

        SoundType cached = CACHE.get(id);
        if (cached != null) return Optional.of(cached);

        Optional<SoundType> resolved = doResolve(id);
        resolved.ifPresent(it -> CACHE.put(id, it));
        return resolved;
    }

    public static Optional<SoundType> first(String... ids) {
        for (String id : ids) {
            Optional<SoundType> resolved = resolve(id);
            if (resolved.isPresent()) return resolved;
        }
        return Optional.empty();
    }

    public static SoundType firstOrThrow(String... ids) {
        return first(ids).orElseThrow(() -> new IllegalArgumentException(
                "None of " + String.join(", ", ids) + " exist on Minecraft " + ServerVersion.asString()));
    }

    private static Optional<SoundType> doResolve(String rawId) {
        String name = normalize(rawId);

        try {
            return Optional.of(new SoundType(Sound.valueOf(name)));
        } catch (IllegalArgumentException ignored) {
            return Optional.empty();
        }
    }

    private static String normalize(String id) {
        String name = id.trim();
        int colon = name.indexOf(':');
        if (colon > -1 && name.substring(0, colon).equalsIgnoreCase("minecraft")) {
            name = name.substring(colon + 1);
        }
        return name.toUpperCase(Locale.ROOT).replace(' ', '_').replace('-', '_').replace('.', '_');
    }

    public Sound sound() {
        return this.sound;
    }

    public void play(Player player) {
        this.play(player, 1.0F, 1.0F);
    }

    public void play(Player player, float volume, float pitch) {
        if (player == null) return;
        player.playSound(player.getLocation(), this.sound, volume, pitch);
    }

    public void playAt(Location location, float volume, float pitch) {
        if (location == null || location.getWorld() == null) return;
        location.getWorld().playSound(location, this.sound, volume, pitch);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof SoundType)) return false;
        return this.sound == ((SoundType) other).sound;
    }

    @Override
    public int hashCode() {
        return this.sound.hashCode();
    }

    @Override
    public String toString() {
        return "SoundType(" + this.sound.name() + ")";
    }
}
