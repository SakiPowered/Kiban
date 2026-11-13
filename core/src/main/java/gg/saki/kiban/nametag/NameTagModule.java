package gg.saki.kiban.nametag;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.module.data.KibanModule;
import gg.saki.kiban.nametag.adapter.NameTagAdapter;
import gg.saki.kiban.nametag.entry.NameTagEntry;
import gg.saki.kiban.nametag.listener.NameTagInvisibilityListener;
import gg.saki.kiban.nametag.listener.NameTagListener;
import gg.saki.kiban.nametag.thread.NameTagThread;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author ROH0N
 */
public class NameTagModule extends KibanModule<Kiban> {

    @Getter @Setter private NameTagAdapter adapter = null;

    private final Map<String, NameTagEntry> entries = new ConcurrentHashMap<>();
    private final Map<UUID, NameTag> nametags = new ConcurrentHashMap<>();

    private final NameTagThread thread = new NameTagThread();

    @Override
    public void onEnable(Kiban kiban) {
        this.thread.start();
    }

    @Override
    public void onDisable(Kiban kiban) {
        this.thread.interrupt();
    }

    @Override
    public List<Listener> getListeners() {
        List<Listener> toReturn = new ArrayList<>();

        toReturn.add(new NameTagListener());

        toReturn.add(new NameTagInvisibilityListener());

        return toReturn;
    }

    public NameTag create(Player player) {
        NameTag toReturn = this.nametags.get(player.getUniqueId());

        if (toReturn == null) {
            toReturn = new NameTag(player);
            this.nametags.put(player.getUniqueId(), toReturn);
        }

        return toReturn;
    }

    public void destroy(Player player) {
        this.nametags.remove(player.getUniqueId());
    }

    public void update(Player player) {
        this.update(player, Bukkit.getServer().getOnlinePlayers());
    }

    public void update(Player player, Player target) {
        this.update(player, Collections.singletonList(target));
    }

    public void update(Player player, Collection<? extends Player> players) {
        players.forEach(it -> {
            NameTag tag = this.nametags.get(it.getUniqueId());
            if (tag != null) {
                tag.addUpdates(player.getUniqueId());
            }
        });
    }

    public void updateAll(Player player) {
        this.updateAll(player, Bukkit.getServer().getOnlinePlayers());
    }

    public void updateAll(Player player, Collection<? extends Player> players) {
        for (Player target : players) {
            NameTag tag = this.nametags.get(target.getUniqueId());
            if (tag != null) {
                tag.addUpdates(player.getUniqueId());
            }
        }

        NameTag playerTag = this.nametags.get(player.getUniqueId());
        if (playerTag != null) {
            for (Player people : players) {
                playerTag.addUpdates(people.getUniqueId());
            }
        }
    }

    public void register(NameTagEntry entry) {
        this.entries.put(entry.getTeam().toLowerCase(), entry);
    }

    public NameTag getNameTagByPlayer(Player player) {
        return this.nametags.get(player.getUniqueId());
    }

    public Map<String, NameTagEntry> getAllEntries() {
        return this.entries;
    }

    public NameTagEntry getEntryByTeam(String team) {
        return this.entries.get(team.toLowerCase());
    }
}
