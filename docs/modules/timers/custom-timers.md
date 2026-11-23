---
description: Server-wide countdowns like an event timer, started in-game or from code.
icon: hourglass-half
---

# CustomTimerType

A custom timer is a **server-wide** countdown, not tied to a player. Use it for things like an
event starting, a KOTH capture or a restart warning. Each one is a `CustomTimer`, and its
`CustomTimerType` holds the id, text and duration.

```java
TimerModule timers = Kiban.getInstance().getModule(TimerModule.class);
```

## From in-game

Staff can manage custom timers with commands:

| Command | Permission | What it does |
| --- | --- | --- |
| `/customtimer create <name> <duration> <text...>` | `kiban.command.customtimer.create` | Start a countdown |
| `/customtimer delete <name>` | `kiban.command.customtimer.delete` | Stop it early |
| `/customtimer list` | `kiban.command.customtimer.list` | List running countdowns and the time left |

```
/customtimer create koth 15m <gold><b>KOTH
/customtimer create restart 1h30m <red>Restart
```

Durations use the same format as commands: `30s`, `10m`, `1h30m`, `2d`.

## From code

```java
CustomTimer koth = new CustomTimer(TimeUnit.MINUTES.toMillis(15), "koth", "<gold><b>KOTH", true);

timers.addCustomTimer("koth", koth);
```

| Constructor argument | What it is |
| --- | --- |
| `duration` | How long, in milliseconds |
| `id` | The name, used with `/customtimer delete` |
| `text` | The label to show, in MiniMessage |
| `display` | Whether it should show on the scoreboard (`isScoreboardDisplay`) |

Adding a timer with a name that's already running restarts it with the new duration instead of
adding a second one. Names aren't case-sensitive.

| Method | What it does |
| --- | --- |
| `addCustomTimer(name, timer)` | Start a countdown |
| `removeCustomTimer(name)` | Stop it early. Returns the timer, or `null` if there wasn't one |
| `getAllCustomTimers()` | Every running countdown, by name |

## Showing custom timers

Custom timers aren't drawn for you. Add them to your [scoreboard](../scoreboard.md) or
[boss bar](../boss-bars.md):

```java
for (CustomTimer timer : timers.getAllCustomTimers().values()) {
    if (timer.getType().isScoreboardDisplay()) {
        lines.add(timer.getText() + ": <white>" + TimeUtil.formatIntoMMSS(timer.getRemaining()));
    }
}
```

Custom timers have no icon, so they don't show on Lunar Client's cooldown HUD.

## Reacting when it ends

When a custom timer runs out, it's removed and a `TimerExpireEvent` fires with no player:

```java
@EventHandler
public void onExpire(TimerExpireEvent event) {
    if (event.getTimer() instanceof CustomTimerType type && type.getId().equals("koth")) {
        Koth.start();
    }
}
```

{% hint style="danger" %}
For custom timers, `TimerExpireEvent` fires **off the main thread**. Schedule anything that
touches the world with `Bukkit.getScheduler().runTask(...)`.
{% endhint %}
