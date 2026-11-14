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

/**
 * @author ROH0N
 */
public class HologramInteractions {

    public static final long CLICK_COOLDOWN = 250L;

    private final Map<Integer, HologramLine> hitboxes = new ConcurrentHashMap<>();
    private final Map<UUID, HologramLine> targets = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastClick = new ConcurrentHashMap<>();

    public void registerHitbox(int entityId, HologramLine line) {
        this.hitboxes.put(entityId, line);
    }

    public void unregisterHitbox(int entityId) {
        this.hitboxes.remove(entityId);
    }

    public HologramLine getByHitbox(int entityId) {
        return this.hitboxes.get(entityId);
    }

    public HologramLine getTarget(Player player) {
        return this.targets.get(player.getUniqueId());
    }

    public void retarget(Player player, HologramLine line) {
        HologramLine previous = line == null
                ? this.targets.remove(player.getUniqueId())
                : this.targets.put(player.getUniqueId(), line);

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

    public void release(Player player, HologramLine line, boolean restore) {
        if (this.targets.remove(player.getUniqueId(), line) && restore) {
            line.hoverExit(player);
        }
    }

    public void forget(HologramLine line) {
        this.targets.values().removeIf(it -> it == line);
    }

    public void forget(UUID uuid) {
        this.targets.remove(uuid);
        this.lastClick.remove(uuid);
    }

    public boolean isTargeted(HologramLine line) {
        return this.targets.containsValue(line);
    }

    public List<Player> targeting(HologramLine line) {
        List<Player> players = new ArrayList<>();

        for (Map.Entry<UUID, HologramLine> entry : this.targets.entrySet()) {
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

    public boolean click(Player player, HologramLine line, EntityInteractAction action) {
        Hologram hologram = line.getParent();

        if (hologram == null || !line.isClickable() || !line.isSpawned()) {
            return false;
        }

        if (hologram.findTarget(player) != line) {
            return false;
        }

        long now = System.currentTimeMillis();
        Long last = this.lastClick.get(player.getUniqueId());

        if (last != null && now - last < CLICK_COOLDOWN) {
            return false;
        }

        this.lastClick.put(player.getUniqueId(), now);

        HologramLineClickEvent event = new HologramLineClickEvent(player, hologram, line, hologram.getLines().indexOf(line), action);

        Bukkit.getServer().getPluginManager().callEvent(event);

        if (event.isCancelled()) {
            return false;
        }

        line.click(player, action);

        return true;
    }
}
