---
description: Global and per-player boss bars, including timed and countdown bars.
icon: bars-progress
---

# Boss bars

The boss bar module shows bars at the top of the screen. Each bar comes from an adapter, and a
player can see several at once.

```java
BossBarModule bossBars = Kiban.getInstance().getModule(BossBarModule.class);
```

There are two places to add a bar:

| Method | Who sees it |
| --- | --- |
| `addAdapter(adapter)` | Every player (unless the adapter's `isVisible` says no) |
| `addAdapter(player, adapter)` | Only that player |

Bars update 10 times a second.

## A simple bar

```java
bossBars.addAdapter(new BossBarAdapter() {
    @Override
    public String getTitle(Player player) {
        return "<aqua>Welcome, <white>" + player.getName() + "<aqua>! Play at <white>saki.gg";
    }
});
```

## Adapter methods

| Method | Default | What it does |
| --- | --- | --- |
| `getTitle(player)` | required | The text |
| `getProgress(player)` | `1.0` | How full the bar is, from `0.0` to `1.0` |
| `getColor(player)` | `WHITE` | `PINK`, `BLUE`, `RED`, `GREEN`, `YELLOW`, `PURPLE` or `WHITE` |
| `getStyle(player)` | `SOLID` | `SOLID`, `SEGMENTED_6`, `SEGMENTED_10`, `SEGMENTED_12` or `SEGMENTED_20` |
| `isVisible(player)` | `true` | Return `false` to hide the bar from this player |

{% hint style="danger" %}
Adapters are called from Kiban's boss bar thread, not the main thread. Only read values here.
{% endhint %}

```java
bossBars.addAdapter(new BossBarAdapter() {
    @Override
    public String getTitle(Player player) {
        return "<red>❤ Health: <white>" + (int) player.getHealth();
    }

    @Override
    public double getProgress(Player player) {
        return player.getHealth() / player.getMaxHealth();
    }

    @Override
    public BarColor getColor(Player player) {
        return player.getHealth() < 6 ? BarColor.RED : BarColor.GREEN;
    }

    @Override
    public BarStyle getStyle(Player player) {
        return BarStyle.SEGMENTED_10;
    }

    @Override
    public boolean isVisible(Player player) {
        return Matches.isInGame(player);
    }
});
```

## Timed bars

A `TimedBossBarAdapter` removes itself after a set time and then runs `onFinish` on the main thread.

| Method | What it does |
| --- | --- |
| `getRemaining()` | Milliseconds left |
| `getTimeLeft()` | Time left as `mm:ss` |
| `isExpired()` | Whether the time is up |
| `restart()` | Start the time again from the full duration |
| `onFinish()` | Override it to run code when the time is up |

```java
bossBars.addAdapter(new TimedBossBarAdapter(10, TimeUnit.SECONDS) {
    @Override
    public String getTitle(Player player) {
        return "<gold>Double XP is active! <white>" + this.getTimeLeft();
    }

    @Override
    public void onFinish() {
        Bukkit.broadcast(ChatUtil.translate("<gray>Double XP has ended."));
    }
});
```

## Countdown bars

A `CountdownBossBarAdapter` is a timed bar whose progress drains from full to empty:

```java
bossBars.addAdapter(player, new CountdownBossBarAdapter(30, TimeUnit.SECONDS) {
    @Override
    public String getTitle(Player player) {
        return "<red>Match starts in <white>" + this.getTimeLeft();
    }

    @Override
    public BarColor getColor(Player player) {
        return BarColor.RED;
    }

    @Override
    public void onFinish() {
        Matches.start(player);
    }
});
```

## Removing bars

Keep a reference to the adapter so you can remove it:

```java
BossBarAdapter announcement = new BossBarAdapter() { ... };

bossBars.addAdapter(announcement);
bossBars.removeAdapter(announcement);

bossBars.addAdapter(player, announcement);
bossBars.removeAdapter(player, announcement);
bossBars.clearAdapters(player); // remove all of one player's bars
```

Adding the same adapter twice does nothing, and a player's own bars are removed when they leave.
