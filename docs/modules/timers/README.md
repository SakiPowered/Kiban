---
description: Per-player timers and server-wide countdowns, with Lunar Client cooldown support.
icon: stopwatch
---

# Timers

Kiban has two kinds of timer:

| Type | Counts down for | Example |
| --- | --- | --- |
| [`PlayerTimerType`](player-timers.md) | One player | Combat tag, ender pearl cooldown, spawn protection |
| [`CustomTimerType`](custom-timers.md) | The whole server | Event start, KOTH, restart warning |

```java
TimerModule timers = Kiban.getInstance().getModule(TimerModule.class);
```

<table data-view="cards">
<thead><tr><th></th><th></th><th data-hidden data-card-target data-type="content-ref"></th></tr></thead>
<tbody>
<tr><td><strong>PlayerTimerType</strong></td><td>Cooldowns and tags for one player, shown on Lunar Client's cooldown HUD.</td><td><a href="player-timers.md">PlayerTimerType</a></td></tr>
<tr><td><strong>CustomTimerType</strong></td><td>Server-wide countdowns, started in-game by staff or from code.</td><td><a href="custom-timers.md">CustomTimerType</a></td></tr>
</tbody>
</table>

{% hint style="info" %}
Every duration is in **milliseconds**. Use `TimeUnit.SECONDS.toMillis(15)` to avoid mistakes.
{% endhint %}

Timers aren't drawn on the scoreboard for you. See [Showing timers](../scoreboard.md#showing-timers).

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

`getPlayer()` is `null` on events for [custom timers](custom-timers.md), since they don't belong to a player.

## Built-in commands

| Command | Permission |
| --- | --- |
| `/timer add <timer> <duration> [player]` | `kiban.command.timer.add` |
| `/timer remove <timer> [player]` | `kiban.command.timer.remove` |

For example, `/timer add combat 30s Notch`.

The custom timer commands are on the [CustomTimerType](custom-timers.md#from-in-game) page.
