package gg.saki.kiban.timer;

import com.lunarclient.apollo.Apollo;
import com.lunarclient.apollo.common.icon.ItemStackIcon;
import com.lunarclient.apollo.module.cooldown.Cooldown;
import com.lunarclient.apollo.module.cooldown.CooldownModule;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.module.data.KibanModule;
import gg.saki.kiban.command.CommandModule;
import gg.saki.kiban.timer.command.TimerAddCommand;
import gg.saki.kiban.timer.command.TimerRemoveCommand;
import gg.saki.kiban.timer.command.custom.CustomTimerCreateCommand;
import gg.saki.kiban.timer.command.custom.CustomTimerDeleteCommand;
import gg.saki.kiban.timer.command.custom.CustomTimerListCommand;
import gg.saki.kiban.timer.command.parameter.PlayerTimerParameterAdapter;
import gg.saki.kiban.timer.custom.CustomTimer;
import gg.saki.kiban.timer.event.TimerAddEvent;
import gg.saki.kiban.timer.event.TimerRemoveEvent;
import gg.saki.kiban.timer.listener.TimerListener;
import gg.saki.kiban.timer.player.PlayerTimer;
import gg.saki.kiban.timer.player.PlayerTimerType;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author ROH0N
 */
public class TimerModule extends KibanModule<Kiban> {

    private final Map<String, CustomTimer> custom = new ConcurrentHashMap<>();

    private final Map<String, TimerType> timersById = new HashMap<>();

    private final Map<UUID, List<PlayerTimer>> timers = new ConcurrentHashMap<>();
    private final Map<UUID, Map<String, PlayerTimer>> timersByPlayer = new ConcurrentHashMap<>();

    @Getter private CooldownModule module;

    @Override
    public void onEnable(Kiban kiban) {
        CommandModule commandModule = kiban.getModule(CommandModule.class);
        commandModule.registerClass(TimerAddCommand.class);
        commandModule.registerClass(TimerRemoveCommand.class);
        commandModule.registerClass(CustomTimerListCommand.class);
        commandModule.registerClass(CustomTimerCreateCommand.class);
        commandModule.registerClass(CustomTimerDeleteCommand.class);
        commandModule.registerAdapter(PlayerTimerType.class, new PlayerTimerParameterAdapter());

        this.initModule(kiban, 0);
    }

    private void initModule(Kiban kiban, int attempt) {
        Bukkit.getServer().getScheduler().runTaskLater(kiban, () -> {
            if (this.isApolloReady()) {
                this.module = Apollo.getModuleManager().getModule(CooldownModule.class);
            } else if (attempt < 100) {
                this.initModule(kiban, attempt + 1);
            }
        }, 15L);
    }

    public boolean isApolloReady() {
        try {
            return Apollo.getModuleManager() != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private void showCooldown(Player player, TimerType type, long remaining) {
        if (this.module == null || type.getIcon() == null) {
            return;
        }

        Apollo.getPlayerManager().getPlayer(player.getUniqueId()).ifPresent(apolloPlayer ->
                this.module.displayCooldown(apolloPlayer, Cooldown.builder()
                        .name(type.getId())
                        .icon(ItemStackIcon.builder().itemName(type.getIcon().name()).build())
                        .duration(Duration.ofMillis(remaining))
                        .build()
                )
        );
    }

    private void hideCooldown(Player player, TimerType type) {
        if (this.module == null) {
            return;
        }

        Apollo.getPlayerManager().getPlayer(player.getUniqueId()).ifPresent(apolloPlayer ->
                this.module.removeCooldown(apolloPlayer, type.getId())
        );
    }

    @Override
    public void onDisable(Kiban kiban) {
    }

    @Override
    public List<Listener> getListeners() {
        return Collections.singletonList(new TimerListener());
    }

    public void register(TimerType type, JavaPlugin plugin) {
        type.setPlugin(plugin);

        if (type instanceof Listener) {
            Bukkit.getServer().getPluginManager().registerEvents((Listener) type, plugin);
        }

        this.timersById.put(type.getId().toLowerCase(), type);
    }

    public void unregister(TimerType type) {

        if (type instanceof Listener) {
            HandlerList.unregisterAll((Listener) type);
        }

        this.timersById.remove(type.getId().toLowerCase());
    }

    public Map<String, CustomTimer> getAllCustomTimers() {
        return this.custom;
    }

    public Timer<?> getTimer(Player player, TimerType type) {
        Map<String, PlayerTimer> map = this.timersByPlayer.get(player.getUniqueId());

        return map == null ? null : map.get(type.getId());
    }

    public boolean hasTimer(Player player, TimerType type) {
        Map<String, PlayerTimer> map = this.timersByPlayer.get(player.getUniqueId());

        if (map == null) {
            return false;
        }

        PlayerTimer timer = map.get(type.getId());

        return timer != null && timer.getRemaining() > 0L;
    }

    public void addTimer(UUID offline, PlayerTimerType type) {
        this.addTimer(offline, type, type.getDuration(), false);
    }

    public void addTimer(UUID offline, PlayerTimerType type, long duration) {
        this.addTimer(offline, type, duration, false);
    }

    public void addTimer(UUID offline, PlayerTimerType type, long duration, boolean paused) {
        List<PlayerTimer> timers = this.timers.computeIfAbsent(offline, k -> new ArrayList<>());
        Map<String, PlayerTimer> timersByPlayer = this.timersByPlayer.computeIfAbsent(offline, k -> new HashMap<>());

        PlayerTimer timer = timersByPlayer.get(type.getId());

        if (timer == null) {
            timer = new PlayerTimer(duration, type, offline);

            timers.add(timer);
            timersByPlayer.put(type.getId(), timer);

            if (paused) {
                timer.setPaused(true);
            }

            timer.runTaskTimerAsynchronously(Kiban.getInstance(), 1L, 1L);
        } else {
            timer.setRemaining(duration);

            if (timer.isPaused() != paused) {
                timer.setPaused(paused);
            }
        }
    }

    public void addTimer(Player player, PlayerTimerType type) {
        this.addTimer(player, type, type.getDuration(), false);
    }

    public void addTimer(Player player, PlayerTimerType type, long duration) {
        this.addTimer(player, type, duration, false);
    }

    public void addTimer(Player player, PlayerTimerType type, long duration, boolean paused) {
        List<PlayerTimer> timers = this.timers.computeIfAbsent(player.getUniqueId(), k -> new ArrayList<>());
        Map<String, PlayerTimer> timersByPlayer = this.timersByPlayer.computeIfAbsent(player.getUniqueId(), k -> new HashMap<>());

        PlayerTimer timer = timersByPlayer.get(type.getId());

        if (timer == null) {

            TimerAddEvent event = new TimerAddEvent(type, player, duration);

            event.setPaused(paused);

            Bukkit.getServer().getPluginManager().callEvent(event);

            if (event.isCancelled()) {
                return;
            }

            timer = new PlayerTimer(event.getDuration(), type, player.getUniqueId());

            timers.add(timer);
            timersByPlayer.put(type.getId(), timer);

            timer.runTaskTimerAsynchronously(Kiban.getInstance(), 1L, 1L);

            if (paused) {
                timer.setPaused(true);
            } else {
                this.showCooldown(player, type, timer.getRemaining());
            }

            type.onTimerAdd(player, duration);
        } else {
            timer.setRemaining(duration);

            if (timer.isPaused() != paused) {
                if (paused) {
                    this.hideCooldown(player, type);
                }

                timer.setPaused(paused);
            } else {
                this.showCooldown(player, type, timer.getRemaining());
            }
        }
    }

    public long getRemaining(UUID player, TimerType type) {
        Map<String, PlayerTimer> map = this.timersByPlayer.get(player);

        if (map == null) {
            return 0L;
        }

        PlayerTimer timer = map.get(type.getId());

        return timer == null ? 0L : timer.getRemaining();
    }

    public long getRemaining(Player player, TimerType type) {
        return this.getRemaining(player.getUniqueId(), type);
    }

    public void removeTimer(Player player, PlayerTimerType type) {
        Map<String, PlayerTimer> map = this.timersByPlayer.get(player.getUniqueId());
        PlayerTimer timer = map == null ? null : map.remove(type.getId());

        if (timer == null) {
            return;
        }

        List<PlayerTimer> list = this.timers.get(player.getUniqueId());
        if (list != null) {
            list.remove(timer);
        }

        if (timer.getRemaining() <= 0L) {
            return;
        }

        this.hideCooldown(player, type);

        type.onTimerRemove(player);
        timer.cancel();

        Bukkit.getServer().getPluginManager().callEvent(new TimerRemoveEvent(type, player));
    }

    public void removeTimer(UUID offline, TimerType type) {
        Map<String, PlayerTimer> map = this.timersByPlayer.get(offline);
        PlayerTimer timer = map == null ? null : map.remove(type.getId());

        if (timer == null) {
            return;
        }

        List<PlayerTimer> list = this.timers.get(offline);
        if (list != null) {
            list.remove(timer);
        }

        if (timer.getRemaining() <= 0L) {
            return;
        }

        timer.cancel();
    }

    public PlayerTimer destroy(UUID player, TimerType type) {
        Map<String, PlayerTimer> map = this.timersByPlayer.get(player);

        if (map == null) {
            return null;
        }

        PlayerTimer timer = map.remove(type.getId());

        if (timer != null) {
            List<PlayerTimer> list = this.timers.get(player);

            if (list != null) {
                list.remove(timer);
            }
        }

        return timer;
    }

    public void setPaused(Player player, TimerType type, boolean value) {
        Map<String, PlayerTimer> map = this.timersByPlayer.get(player.getUniqueId());

        if (map == null) {
            return;
        }

        PlayerTimer timer = map.get(type.getId());

        if (timer == null) {
            return;
        }

        timer.setPaused(value);

        if (value) {
            this.hideCooldown(player, type);
        } else {
            this.showCooldown(player, type, timer.getRemaining());
        }
    }

    public List<TimerType> getAllTimerTypes() {
        return new ArrayList<>(this.timersById.values());
    }

    public List<PlayerTimer> getAllTimersByPlayer(Player player) {
        List<PlayerTimer> list = this.timers.get(player.getUniqueId());

        return list == null ? Collections.emptyList() : list;
    }

    public TimerType getTimerTypeByName(String name) {
        return this.timersById.get(name.toLowerCase());
    }

    public void addCustomTimer(String name, CustomTimer timer) {
        CustomTimer cached = this.custom.get(name.toLowerCase());

        if (cached != null) {
            cached.setRemaining(timer.getDuration());
            return;
        }

        TimerAddEvent event = new TimerAddEvent(timer.getType(), null, timer.getDuration());

        event.setPaused(timer.isPaused());

        Bukkit.getServer().getPluginManager().callEvent(event);

        if (event.isCancelled()) {
            return;
        }

        this.custom.put(name.toLowerCase(), timer);

        timer.runTaskTimerAsynchronously(Kiban.getInstance(), 1L, 1L);
    }

    public CustomTimer removeCustomTimer(String name) {
        CustomTimer timer = this.custom.remove(name.toLowerCase());

        if (timer == null) {
            return null;
        }

        timer.cancel();

        Bukkit.getServer().getPluginManager().callEvent(new TimerRemoveEvent(timer.getType()));

        return timer;
    }
}
