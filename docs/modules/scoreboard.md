---
description: A flicker-free sidebar scoreboard with animated titles.
icon: list-ol
---

# Scoreboard

The scoreboard module draws a sidebar for every player. You give it one adapter, and it asks
that adapter for each player's title and lines.

```java
ScoreboardModule scoreboard = Kiban.getInstance().getModule(ScoreboardModule.class);
```

## Setting the adapter

```java
scoreboard.setAdapter(new ScoreboardAdapter() {
    @Override
    public ScoreboardAnimation getAnimation() {
        return null; // no animated title
    }

    @Override
    public String getTitle(Player player) {
        return "<gold><b>SAKI";
    }

    @Override
    public List<String> getScores(Player player) {
        return List.of(
                ScoreboardAdapter.BAR,
                "<yellow>Online: <white>" + Bukkit.getOnlinePlayers().size(),
                "<yellow>Ping: <white>" + player.getPing() + "ms",
                "",
                "<gray>saki.gg",
                ScoreboardAdapter.BAR
        );
    }
});
```

| Method | Default | What it does |
| --- | --- | --- |
| `getTitle(player)` | required | The title. Ignored while an animation is set |
| `getScores(player)` | required | The lines, top to bottom |
| `getAnimation()` | required | An animated title, or `null` |
| `getUpdateInterval()` | `100` | Milliseconds between updates |

`ScoreboardAdapter.BAR` is a gray strikethrough line, a common way to frame the sidebar.

{% hint style="danger" %}
`getTitle` and `getScores` are called from Kiban's scoreboard thread, not the main thread.
Only read values here. Don't change the world or inventories.
{% endhint %}

### Hiding lines

Lines are rebuilt every update, so leave a line out to hide it:

```java
@Override
public List<String> getScores(Player player) {
    List<String> lines = new ArrayList<>();

    lines.add(ScoreboardAdapter.BAR);
    lines.add("<yellow>Kills: <white>" + Stats.getKills(player));

    Match match = Matches.get(player);
    if (match != null) {
        lines.add("<yellow>Map: <white>" + match.getMap());
        lines.add("<yellow>Time: <white>" + TimeUtil.formatIntoMMSS(match.getElapsed()));
    }

    lines.add(ScoreboardAdapter.BAR);
    return lines;
}
```

Return an empty list to clear every line, which hides the sidebar for that player. The sidebar
shows at most 15 lines, and anything past that is cut off.

### Showing timers

[Timers](timers/README.md) aren't added to the sidebar for you. Add a line for each active timer:

```java
TimerModule timers = Kiban.getInstance().getModule(TimerModule.class);

for (PlayerTimer timer : timers.getAllTimersByPlayer(player)) {
    if (timer.getType().isScoreboardDisplay()) {
        lines.add(timer.getType().getScoreboardText() + ": <white>" + TimeUtil.formatIntoMMSS(timer.getRemaining()));
    }
}
```

### Quick setup

For a scoreboard that's the same for everyone, use the builder:

```java
scoreboard.setAdapter(builder -> {
    builder.setTitle("<gold><b>EVENT");
    builder.addLine(ScoreboardAdapter.BAR);
    builder.addLine("<yellow>The event starts soon!");
    builder.addLine(ScoreboardAdapter.BAR);
    builder.setAnimation(new RainbowAnimation("EVENT"));
});
```

## Animated titles

Return a `ScoreboardAnimation` from `getAnimation` to animate the title. Kiban ticks it on its own
timer, so it runs smoothly however often the lines update.

{% hint style="warning" %}
Keep the animation in a field. If `getAnimation` creates a new one each time, it restarts and
never moves. Kiban reads `getAnimation` once, when you call `setAdapter`.
{% endhint %}

```java
public class LobbyScoreboard implements ScoreboardAdapter {

    private final ScoreboardAnimation title = new ShineAnimation("SAKI", NamedTextColor.GOLD, NamedTextColor.WHITE);

    @Override
    public ScoreboardAnimation getAnimation() {
        return this.title;
    }

    @Override
    public String getTitle(Player player) {
        return "<gold><b>SAKI"; // unused while animated
    }

    @Override
    public List<String> getScores(Player player) {
        return List.of("<yellow>Welcome!");
    }
}
```

### Presets

#### TypewriterAnimation

Types the title out letter by letter with a blinking cursor, holds it, then deletes it.

```java
new TypewriterAnimation("SAKI NETWORK", "<gold><b>");
new TypewriterAnimation("SAKI NETWORK", "<gold><b>", "<white>|", 40); // custom cursor, hold for 40 frames
```

#### ShineAnimation

Rests, sweeps a highlight across the title from left to right, then flashes twice.

```java
new ShineAnimation("SAKI", NamedTextColor.GOLD, NamedTextColor.WHITE);
new ShineAnimation("SAKI", NamedTextColor.GOLD, NamedTextColor.WHITE, "<b>", 60); // rest 60 frames between shines
```

#### GradientAnimation

A gradient of any colors flowing through the title.

```java
new GradientAnimation("SAKI", NamedTextColor.GOLD, NamedTextColor.RED);
new GradientAnimation("SAKI", "<b>", 50, TextColor.color(0x00C6FF), TextColor.color(0x0072FF)); // 50 steps per loop
```

#### RainbowAnimation

Every color of the rainbow flowing through the title.

```java
new RainbowAnimation("SAKI");
new RainbowAnimation("SAKI", ""); // not bold
```

#### FlashAnimation

Blinks between two colors, then rests.

```java
new FlashAnimation("SAKI", NamedTextColor.RED, NamedTextColor.WHITE);
new FlashAnimation("SAKI", NamedTextColor.RED, NamedTextColor.WHITE, "<b>", 5, 20); // 5 flashes, rest 20 frames
```

#### ScrollAnimation

Scrolls text that's too long through a fixed-width window, like a marquee.

```java
new ScrollAnimation("Welcome to the Saki Network! ", "<gold>", 12); // 12 characters wide
```

#### ArrowsAnimation

Arrows on each side closing in on the title and back out.

```java
new ArrowsAnimation("SAKI", "<gold><b>", "<yellow>");
new ArrowsAnimation("SAKI", "<gold><b>", "<yellow>", "→", "←"); // custom arrows
```

### Combining animations

Every preset is a `FrameAnimation`, a list of frames played in order. You can chain and adjust them:

| Method | What it does |
| --- | --- |
| `then(animation)` | Play another animation after this one |
| `pause(frames)` | Hold the last frame for a number of frames |
| `hold(frame, frames)` | Add a frame of your own, shown for a number of frames |
| `repeat(times)` | Play this animation several times in a row |
| `withTickRate(ticks)` | Change the speed. Ticks per frame, so higher is slower |

```java
ScoreboardAnimation title = new TypewriterAnimation("SAKI NETWORK", "<gold><b>")
        .then(new ShineAnimation("SAKI NETWORK", NamedTextColor.GOLD, NamedTextColor.YELLOW))
        .then(new GradientAnimation("SAKI NETWORK", NamedTextColor.GOLD, NamedTextColor.RED).repeat(3))
        .pause(20);
```

A chained animation keeps the speed of the first one.

### Your own frames

```java
ScoreboardAnimation title = new FrameAnimation(10L, "<red><b>SAKI", "<gold><b>SAKI", "<yellow><b>SAKI");
```

`TitleText` has the helpers the presets use:

| Method | What it does |
| --- | --- |
| `TitleText.color(text, decoration, color)` | One color for the whole text |
| `TitleText.colorEach(text, decoration, index -> color)` | A color per letter |
| `TitleText.sample(colors, progress)` | A color from a gradient, at a point from 0 to 1 |
| `TitleText.escape(text)` | Escape `<` so text isn't read as MiniMessage |

```java
List<String> frames = new ArrayList<>();

for (int i = 0; i < 4; i++) {
    int lit = i;
    frames.add(TitleText.colorEach("SAKI", "<b>", index -> index == lit ? NamedTextColor.WHITE : NamedTextColor.GOLD));
}

ScoreboardAnimation title = new FrameAnimation(3L, frames);
```
