package gg.saki.kiban.scoreboard;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.module.data.KibanModule;
import gg.saki.kiban.scoreboard.adapter.ScoreboardAdapter;
import gg.saki.kiban.scoreboard.adapter.ScoreboardAdapterBuilder;
import gg.saki.kiban.scoreboard.listener.ScoreboardListener;
import gg.saki.kiban.scoreboard.thread.ScoreboardThread;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.Team;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * @author ROH0N
 */
public class ScoreboardModule extends KibanModule<Kiban> {

    @Getter private ScoreboardAdapter adapter = null;
    private final Map<UUID, Scoreboard> scoreboards = new ConcurrentHashMap<>();

    private BukkitTask animationTask = null;

    private Method componentPrefix = null;
    private boolean componentPrefixLookedUp = false;

    private final ScoreboardThread thread = new ScoreboardThread();

    @Override
    public void onEnable(Kiban kiban) {
        this.thread.start();
    }

    @Override
    public void onDisable(Kiban kiban) {
        this.scoreboards.clear();
        this.thread.interrupt();
    }

    @Override
    public List<Listener> getListeners() {
        List<Listener> toReturn = new ArrayList<>();

        toReturn.add(new ScoreboardListener());

        return toReturn;
    }

    public Scoreboard getScoreboardById(UUID id) {
        return this.scoreboards.get(id);
    }

    public Scoreboard create(Player player) {

        Scoreboard scoreboard = this.scoreboards.get(player.getUniqueId());

        if (scoreboard == null) {
            scoreboard = new Scoreboard(player);
            this.scoreboards.put(player.getUniqueId(), scoreboard);
        }

        return scoreboard;
    }

    public void remove(Player player) {
        this.scoreboards.remove(player.getUniqueId());
    }

    public void destroy(Player player) {
        Scoreboard removed = this.scoreboards.remove(player.getUniqueId());
        if (removed != null) {
            removed.destroy();
        }
    }

    public void setAdapter(ScoreboardAdapter adapter) {

        if (adapter == null) {
            if (this.animationTask != null) {
                this.animationTask.cancel();
                this.animationTask = null;
            }
        } else if (adapter.getAnimation() != null) {

            if (this.animationTask != null) {
                this.animationTask.cancel();
                this.animationTask = null;
            }

            BukkitRunnable task = new BukkitRunnable() {

                @Override
                public void run() {
                    adapter.getAnimation().onTick();
                }

            };

            if (adapter.getAnimation().isAsync()) {
                this.animationTask = task.runTaskTimerAsynchronously(Kiban.getInstance(), adapter.getAnimation().getTickRate(), adapter.getAnimation().getTickRate());
            } else {
                this.animationTask = task.runTaskTimer(Kiban.getInstance(), adapter.getAnimation().getTickRate(), adapter.getAnimation().getTickRate());
            }
        }

        this.adapter = adapter;
    }

    public void setAdapter(Consumer<ScoreboardAdapterBuilder> lambda) {
        ScoreboardAdapterBuilder builder = new ScoreboardAdapterBuilder();
        lambda.accept(builder);
        this.adapter = builder.build();
    }

    public Method getComponentPrefix() {
        if (!this.componentPrefixLookedUp) {
            this.componentPrefixLookedUp = true;

            try {
                this.componentPrefix = Team.class.getMethod("prefix", Component.class);
            } catch (Throwable ignored) {
            }
        }

        return this.componentPrefix;
    }
}
