---
description: Per-player timers and cooldowns, with Lunar Client cooldown support.
icon: stopwatch
---

# Timers

Timers count down for one player, like a combat tag, an ender pearl cooldown or a spawn
protection timer. Kiban tracks them, runs your code when they start and end, and shows them on
Lunar Client's cooldown HUD if Apollo is installed.

```java
TimerModule timers = Kiban.getInstance().getModule(TimerModule.class);
```

{% hint style="info" %}
Every duration is in **milliseconds**. Use `TimeUnit.SECONDS.toMillis(15)` to avoid mistakes.
{% endhint %}

## Making a timer type

Extend `PlayerTimerType`. One object describes the timer, and Kiban creates a timer from it for
each player.

```java
public class CombatTimer extends PlayerTimerType {

    @Override
    public String getId() {
        return "combat";
    }

    @Override
    public Material getIcon() {
        return Material.IRON_SWORD;
    }

    @Override
    public long getDuration() {
        return TimeUnit.SECONDS.toMillis(15);
    }

    @Override
    public String getScoreboardText() {
        return "<red>Combat";
    }

    @Override
    public int getScoreboardPriority() {
        return 1;
    }

    @Override
    public void onTimerAdd(Player player, long duration) {
        ChatUtil.send(player, "<red>You are now in combat.");
    }

    @Override
    public void onTimerRemove(Player player) {
    }

    @Override
    public void onTimerExpire(Player player) {
        ChatUtil.send(player, "<green>You are no longer in combat.");
    }
}
```

| Method | What it does |
| --- | --- |
| `getId()` | A unique id. Used in commands and as the Lunar Client cooldown name |
| `getIcon()` | The item shown on Lunar Client's cooldown HUD. Return `null` to not show it there |
| `getDuration()` | The default length, in milliseconds |
| `getScoreboardText()` | A label you can use when [showing the timer on your scoreboard](scoreboard.md#showing-timers) |
| `isScoreboardDisplay()` | Whether it should show on the scoreboard. Defaults to `true` |
| `getScoreboardPriority()` | For sorting timers on your scoreboard |
| `onTimerAdd(player, duration)` | Runs when the timer starts |
| `onTimerRemove(player)` | Runs when the timer is removed early |
| `onTimerExpire(player)` | Runs when the timer runs out |

{% hint style="danger" %}
`onTimerExpire` runs **off the main thread**. Sending a message is fine, but schedule anything
that touches the world with `Bukkit.getScheduler().runTask(...)`.
{% endhint %}

Register the type once, passing your plugin:

```java
timers.register(new CombatTimer(), this);
```

If the timer type also implements `Listener`, `register` registers it as one, which keeps the
timer's logic in one class:

```java
public class EnderPearlTimer extends PlayerTimerType implements Listener {

    // getId, getIcon, getDuration, ... as above

    @EventHandler
    public void onLaunch(ProjectileLaunchEvent event) {
        if (!(event.getEntity() instanceof EnderPearl) || !(event.getEntity().getShooter() instanceof Player player)) {
            return;
        }

        TimerModule timers = Kiban.getInstance().getModule(TimerModule.class);

        if (timers.hasTimer(player, this)) {
            event.setCancelled(true);
            ChatUtil.send(player, "<red>Wait " + TimeUtil.formatIntoMMSS(timers.getRemaining(player, this)) + " before throwing again.");
            return;
        }

        timers.addTimer(player, this);
    }
}
```

## Using timers

```java
CombatTimer combat = new CombatTimer();
timers.register(combat, this);

timers.addTimer(player, combat);                                // default duration
timers.addTimer(player, combat, TimeUnit.SECONDS.toMillis(30)); // custom duration
timers.addTimer(player, combat, TimeUnit.MINUTES.toMillis(5), true); // start paused

timers.hasTimer(player, combat);     // true while it's running
timers.getRemaining(player, combat); // milliseconds left
timers.setPaused(player, combat, true);
timers.removeTimer(player, combat);
```

Adding a timer the player already has resets it to the new duration instead of adding a second one.

### Example: combat tag

```java
@EventHandler(ignoreCancelled = true)
public void onDamage(EntityDamageByEntityEvent event) {
    if (event.getEntity() instanceof Player victim && event.getDamager() instanceof Player attacker) {
        timers.addTimer(victim, this.combat);
        timers.addTimer(attacker, this.combat);
    }
}

@EventHandler
public void onCommand(PlayerCommandPreprocessEvent event) {
    if (timers.hasTimer(event.getPlayer(), this.combat) && event.getMessage().startsWith("/spawn")) {
        event.setCancelled(true);
        ChatUtil.send(event.getPlayer(), "<red>You can't do that in combat.");
    }
}
```

### Offline players

Timers can be added and removed by UUID, so they keep counting while a player is offline:

```java
timers.addTimer(uuid, combat, TimeUnit.MINUTES.toMillis(10));
timers.getRemaining(uuid, combat);
timers.removeTimer(uuid, combat);
```

### Other methods

| Method | What it does |
| --- | --- |
| `getAllTimersByPlayer(player)` | Every timer a player has |
| `getAllTimerTypes()` | Every registered type |
| `getTimerTypeByName(id)` | Find a type by its id |
| `unregister(type)` | Remove a type |

## Events

| Event | When | Cancellable |
| --- | --- | --- |
| `TimerAddEvent` | A timer is about to start. You can change its duration or pause it | Yes |
| `TimerRemoveEvent` | A timer is removed early | No |
| `TimerExpireEvent` | A timer runs out | No |

```java
@EventHandler
public void onTimerAdd(TimerAddEvent event) {
    if (event.getTimer() instanceof CombatTimer && Ranks.isVip(event.getPlayer())) {
        event.setDuration(TimeUnit.SECONDS.toMillis(10)); // shorter combat tag for VIPs
    }
}
```

## Custom timers

Custom timers are server-wide countdowns, like an event timer, made in-game by staff:

| Command | What it does |
| --- | --- |
| `/customtimer create <name> <duration> <text...>` | Start a countdown. Duration is like `10m` or `1h30m` |
| `/customtimer delete <name>` | Stop it |
| `/customtimer list` | List running countdowns |

From code:

```java
timers.addCustomTimer("koth", new CustomTimer(TimeUnit.MINUTES.toMillis(15), "koth", "<gold>KOTH", true));

for (CustomTimer timer : timers.getAllCustomTimers().values()) {
    lines.add(timer.getText() + ": <white>" + TimeUtil.formatIntoMMSS(timer.getRemaining()));
}
```

## Built-in commands

| Command | Permission |
| --- | --- |
| `/timer add <timer> <duration> [player]` | `kiban.command.timer.add` |
| `/timer remove <timer> [player]` | `kiban.command.timer.remove` |

For example, `/timer add combat 30s Notch`.
