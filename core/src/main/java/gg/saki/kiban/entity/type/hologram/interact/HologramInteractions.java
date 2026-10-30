package gg.saki.kiban.entity.type.hologram.interact;

import gg.saki.kiban.entity.event.EntityInteractEvent.EntityInteractAction;
import gg.saki.kiban.entity.event.HologramLineClickEvent;
import gg.saki.kiban.entity.type.hologram.Hologram;
import gg.saki.kiban.entity.type.hologram.line.HologramLine;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class HologramInteractions {

    public static final long CLICK_COOLDOWN = 250L;

    private static final Map<Integer, HologramLine> HITBOXES = new ConcurrentHashMap<>();
    private static final Map<UUID, HologramLine> TARGETS = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_CLICK = new ConcurrentHashMap<>();

    private HologramInteractions() {
    }

    public static void registerHitbox(int entityId, HologramLine line) {
        HITBOXES.put(entityId, line);
    }

    public static void unregisterHitbox(int entityId) {
        HITBOXES.remove(entityId);
    }

    public static HologramLine getByHitbox(int entityId) {
        return HITBOXES.get(entityId);
    }

    public static HologramLine getTarget(Player player) {
        return TARGETS.get(player.getUniqueId());
    }

    public static void retarget(Player player, HologramLine line) {
        HologramLine previous = line == null
                ? TARGETS.remove(player.getUniqueId())
                : TARGETS.put(player.getUniqueId(), line);

        if (previous == line) {
            return;
        }
        if (previous != null) {
            previous.hoverExit(player);
        }
        if (line != null) {
            line.hoverEnter(player);
        }
    }

    public static void release(Player player, HologramLine line, boolean restore) {
        if (TARGETS.remove(player.getUniqueId(), line) && restore) {
            line.hoverExit(player);
        }
    }

    public static void forget(HologramLine line) {
        TARGETS.values().removeIf(it -> it == line);
    }

    public static void forget(UUID uuid) {
        TARGETS.remove(uuid);
        LAST_CLICK.remove(uuid);
    }

    public static boolean isTargeted(HologramLine line) {
        return TARGETS.containsValue(line);
    }

    public static List<Player> targeting(HologramLine line) {
        List<Player> players = new ArrayList<>();

        for (Map.Entry<UUID, HologramLine> entry : TARGETS.entrySet()) {
            if (entry.getValue() != line) {
                continue;
            }
            Player player = Bukkit.getPlayer(entry.getKey());
            if (player != null && player.isOnline()) {
                players.add(player);
            }
        }

        return players;
    }

    public static boolean click(Player player, HologramLine line, EntityInteractAction action) {
        Hologram hologram = line.getParent();

        if (hologram == null || !line.isClickable() || !line.isSpawned()) {
            return false;
        }

        if (hologram.findTarget(player) != line) {
            return false;
        }

        long now = System.currentTimeMillis();
        Long last = LAST_CLICK.get(player.getUniqueId());
        if (last != null && now - last < CLICK_COOLDOWN) {
            return false;
        }
        LAST_CLICK.put(player.getUniqueId(), now);

        HologramLineClickEvent event = new HologramLineClickEvent(player, hologram, line, hologram.getLines().indexOf(line), action);
        Bukkit.getServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return false;
        }

        line.click(player, action);
        return true;
    }
}
