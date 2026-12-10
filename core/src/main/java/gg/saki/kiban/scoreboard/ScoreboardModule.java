package gg.saki.kiban.scoreboard;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.module.KibanModule;
import gg.saki.kiban.scoreboard.adapter.ScoreboardAdapter;
import gg.saki.kiban.scoreboard.adapter.ScoreboardAdapterBuilder;
import gg.saki.kiban.scoreboard.adapter.animation.ScoreboardAnimation;
import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerCommon;
import gg.saki.kiban.scoreboard.listener.BlankScorePacketListener;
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

    @Getter private ScoreboardAnimation animation = null;
    private BukkitTask animationTask = null;

    private Method componentPrefix = null;
    private boolean componentPrefixLookedUp = false;

    private final ScoreboardThread thread = new ScoreboardThread();

    private PacketListenerCommon blankScoreListener;

    @Override
    public void onEnable(Kiban kiban) {
        this.blankScoreListener = PacketEvents.getAPI().getEventManager().registerListener(new BlankScorePacketListener());
        this.thread.start();
    }

    @Override
    public void onDisable(Kiban kiban) {
        if (this.animationTask != null) {
            this.animationTask.cancel();
            this.animationTask = null;
        }

        if (this.blankScoreListener != null) {
            PacketEvents.getAPI().getEventManager().unregisterListener(this.blankScoreListener);
            this.blankScoreListener = null;
        }

        this.scoreboards.clear();
        this.thread.interrupt();
    }

    @Override
    public List<Listener> getListeners() {
        return List.of(new ScoreboardListener());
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

        if (this.animationTask != null) {
            this.animationTask.cancel();
            this.animationTask = null;
        }

        ScoreboardAnimation animation = adapter == null ? null : adapter.getAnimation();

        this.animation = animation;

        if (animation != null) {
            long rate = Math.max(1L, animation.getTickRate());

            BukkitRunnable task = new BukkitRunnable() {

                @Override
                public void run() {
                    animation.onTick();
                }

            };

            if (animation.isAsync()) {
                this.animationTask = task.runTaskTimerAsynchronously(Kiban.getInstance(), rate, rate);
            } else {
                this.animationTask = task.runTaskTimer(Kiban.getInstance(), rate, rate);
            }
        }

        this.adapter = adapter;
    }

    public void setAdapter(Consumer<ScoreboardAdapterBuilder> lambda) {
        ScoreboardAdapterBuilder builder = new ScoreboardAdapterBuilder();
        lambda.accept(builder);
        this.setAdapter(builder.build());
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
