package gg.saki.kiban.bossbar;

import java.util.logging.Level;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.module.data.KibanModule;
import gg.saki.kiban.bossbar.adapter.BossBarAdapter;
import gg.saki.kiban.bossbar.adapter.TimedBossBarAdapter;
import gg.saki.kiban.bossbar.listener.BossBarListener;
import gg.saki.kiban.bossbar.thread.BossBarThread;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @author ROH0N
 */
public class BossBarModule extends KibanModule<Kiban> {

    private final List<BossBarAdapter> adapters = new CopyOnWriteArrayList<>();
    private final Map<UUID, List<BossBarAdapter>> personal = new ConcurrentHashMap<>();

    private final Map<UUID, BossBarView> views = new ConcurrentHashMap<>();

    private final BossBarThread thread = new BossBarThread();

    @Override
    public void onEnable(Kiban kiban) {
        this.thread.start();
    }

    @Override
    public void onDisable(Kiban kiban) {
        this.views.clear();
        this.thread.interrupt();
    }

    @Override
    public List<Listener> getListeners() {
        List<Listener> toReturn = new ArrayList<>();

        toReturn.add(new BossBarListener());

        return toReturn;
    }

    public void addAdapter(BossBarAdapter adapter) {
        ((CopyOnWriteArrayList<BossBarAdapter>) this.adapters).addIfAbsent(adapter);
    }

    public void removeAdapter(BossBarAdapter adapter) {
        this.adapters.remove(adapter);
    }

    public void addAdapter(Player player, BossBarAdapter adapter) {
        ((CopyOnWriteArrayList<BossBarAdapter>) this.personal.computeIfAbsent(player.getUniqueId(), uuid -> new CopyOnWriteArrayList<>()))
                .addIfAbsent(adapter);

        this.refresh(player);
    }

    public void removeAdapter(Player player, BossBarAdapter adapter) {
        List<BossBarAdapter> adapters = this.personal.get(player.getUniqueId());

        if (adapters != null && adapters.remove(adapter)) {
            this.refresh(player);
        }
    }

    public void clearAdapters(Player player) {
        if (this.personal.remove(player.getUniqueId()) != null) {
            this.refresh(player);
        }
    }

    public List<BossBarAdapter> getAdapters(Player player) {
        return this.personal.getOrDefault(player.getUniqueId(), Collections.emptyList());
    }

    public List<BossBarAdapter> getVisible(Player player) {
        List<BossBarAdapter> toReturn = new ArrayList<>();

        this.collect(toReturn, player, this.adapters);
        this.collect(toReturn, player, this.getAdapters(player));

        return toReturn;
    }

    public void update(Player player) {
        this.views.computeIfAbsent(player.getUniqueId(), uuid -> new BossBarView())
                .render(player, this.getVisible(player));
    }

    public void tick() {
        this.expire(this.adapters);
        this.personal.values().forEach(this::expire);

        this.views.keySet().removeIf(uuid -> Bukkit.getServer().getPlayer(uuid) == null);

        for (Player player : Bukkit.getServer().getOnlinePlayers()) {
            try {
                this.update(player);
            } catch (Exception e) {
                Kiban.getInstance().getLogger().log(Level.SEVERE, "Failed to update the boss bar for " + player.getName(), e);
            }
        }
    }

    public void pause(Player player) {
        this.views.computeIfAbsent(player.getUniqueId(), uuid -> new BossBarView()).pause();
    }

    public void reset(Player player) {
        BossBarView view = this.views.get(player.getUniqueId());

        if (view != null) {
            view.reset(player);
            this.update(player);
        }
    }

    public void destroy(Player player) {
        this.views.remove(player.getUniqueId());
        this.personal.remove(player.getUniqueId());
    }

    private void refresh(Player player) {
        if (player.isOnline()) {
            this.update(player);
        }
    }

    private void collect(List<BossBarAdapter> into, Player player, List<BossBarAdapter> adapters) {
        for (BossBarAdapter adapter : adapters) {

            if (adapter instanceof TimedBossBarAdapter && ((TimedBossBarAdapter) adapter).isExpired()) {
                continue;
            }

            if (!into.contains(adapter) && adapter.isVisible(player)) {
                into.add(adapter);
            }
        }
    }

    private void expire(List<BossBarAdapter> adapters) {
        for (BossBarAdapter adapter : adapters) {

            if (!(adapter instanceof TimedBossBarAdapter)) {
                continue;
            }

            TimedBossBarAdapter timed = (TimedBossBarAdapter) adapter;

            if (timed.isExpired() && adapters.remove(timed)) {
                Bukkit.getServer().getScheduler().runTask(Kiban.getInstance(), timed::onFinish);
            }
        }
    }
}
