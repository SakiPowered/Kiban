# Scoreboard

```java
ScoreboardModule scoreboard = Kiban.getInstance().getModule(ScoreboardModule.class);

scoreboard.setAdapter(new ScoreboardAdapter() {
    @Override
    public ScoreboardAnimation getAnimation() {
        return null;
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
                ScoreboardAdapter.BAR
        );
    }
});
```

## Animated titles

Return a `ScoreboardAnimation` from `getAnimation` to animate the title. These presets work out of the box:

| Preset | Does |
| --- | --- |
| `TypewriterAnimation` | Types the title out with a blinking cursor, holds it, then deletes it |
| `ShineAnimation` | Rests, sweeps a highlight across the title, then flashes twice |
| `GradientAnimation` | A gradient of any colors flowing through the title |
| `RainbowAnimation` | Every color of the rainbow flowing through the title |
| `FlashAnimation` | Blinks between two colors, then rests |
| `ScrollAnimation` | Scrolls long text through a fixed width window like a marquee |
| `ArrowsAnimation` | Arrows on each side closing in on the title and back out |

```java
private final ScoreboardAnimation title = new ShineAnimation("SAKI", NamedTextColor.GOLD, NamedTextColor.WHITE);

@Override
public ScoreboardAnimation getAnimation() {
    return this.title;
}
```

Every preset is a `FrameAnimation`, so they can be chained with `then`, `pause`, `hold` and `repeat`, sped up or slowed down with `withTickRate`,
or you can pass your own frames:

```java
ScoreboardAnimation title = new TypewriterAnimation("SAKI NETWORK", "<gold><b>")
        .then(new ShineAnimation("SAKI NETWORK", NamedTextColor.GOLD, NamedTextColor.YELLOW))
        .then(new GradientAnimation("SAKI NETWORK", NamedTextColor.GOLD, NamedTextColor.RED).repeat(3));

ScoreboardAnimation custom = new FrameAnimation(10L, "<red><b>SAKI", "<gold><b>SAKI", "<yellow><b>SAKI");
```

Keep the animation in a field, so it keeps its place between calls. `TitleText` has the helpers the presets use, like coloring each letter on its own.
