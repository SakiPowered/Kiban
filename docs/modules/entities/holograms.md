---
description: Floating text, items and clickable lines, made from TextDisplay and ItemDisplay entities.
icon: align-center
---

# Holograms

A hologram is a stack of floating lines. Each text line is a `TextDisplay` and each item line is
an `ItemDisplay`. A clickable line also gets an invisible `Interaction` entity that catches clicks.

```java
EntityModule entities = Kiban.getInstance().getModule(EntityModule.class);
```

```java
Hologram hologram = new Hologram(UUID.randomUUID(), "spawn-info", location);

hologram.setPersistent(false);
hologram.addText("<gold><b>Welcome to Saki");
hologram.addText("<gray>There are <white>{online}</white> players online");
hologram.addItem(new ItemStack(Material.NETHER_STAR));
hologram.addButton("<green>[Click to play]", (player, action) -> player.performCommand("play"));

entities.register(hologram);
```

## Editing lines

Lines are numbered from `0` at the top.

| Method | What it does |
| --- | --- |
| `addText(text)` | Add a text line at the bottom |
| `addText(index, text)` | Insert a text line |
| `addItem(item)` | Add a floating item |
| `addButton(text, action)` | Add a clickable text line |
| `setText(index, text)` | Change a line's text |
| `setText(lines...)` | Replace every line at once |
| `setItem(index, item)` | Change a line to an item |
| `remove(index)` | Remove a line |
| `moveLine(index, delta)` | Move a line up (negative) or down (positive) |
| `getLine(index)` / `size()` | Read lines |

```java
hologram.setText(1, "<gray>Event starts in <white>5 minutes");
hologram.moveLine(2, -1);
```

## Clickable lines

`addButton` returns the line, and the action receives the player and whether they left or right
clicked. Players see the line grow when they look at it.

```java
hologram.addButton("<yellow>[Vote]", (player, action) -> {
    if (action == EntityInteractEvent.EntityInteractAction.RIGHT_CLICK) {
        Votes.open(player);
    }
});
```

## Placeholders

Add a `HologramAdapter` to fill in placeholders. It returns a map of placeholder → value for each
viewer, and text lines are updated about once a second.

```java
entities.addAdapter(player -> {
    HashMap<String, Object> placeholders = new HashMap<>();
    placeholders.put("{online}", Bukkit.getOnlinePlayers().size());
    placeholders.put("{player}", player.getName());
    placeholders.put("{kills}", Stats.getKills(player));
    return placeholders;
});
```

Adapters apply to every hologram, so one adapter can hold all your placeholders.

## Display options

| Method | What it does |
| --- | --- |
| `setBillboard(billboard)` | How lines turn to face players: `CENTER` (default, always faces you), `VERTICAL`, `HORIZONTAL` or `FIXED` |
| `setLineGap(gap)` | Extra space between lines, in blocks. Default `0.05` |
| `setViewRange(range)` | How far away it can be seen, as a multiplier. Default `1.0` |

Text lines have more options. Get the line with `getLine(index)` and cast it to `HologramTextLine`:

```java
HologramTextLine line = (HologramTextLine) hologram.getLine(0);

line.setAlignment(TextAlignment.LEFT); // CENTER, LEFT or RIGHT
line.setShadowed(true);
line.setSeeThrough(true);              // visible through blocks
line.setLineWidth(200);                // wrap width in pixels
```

Item lines can change how the item is shown with `setItemTransform`.
