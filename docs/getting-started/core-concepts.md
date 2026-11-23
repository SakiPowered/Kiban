---
description: Modules, adapters, MiniMessage and threading. Read this before the module pages.
icon: lightbulb
---

# Core concepts

## Modules

Kiban is split into modules. Each one is a single class that you get from the Kiban instance:

```java
MenuModule menus = Kiban.getInstance().getModule(MenuModule.class);
```

These modules are always enabled:

| Module | Page |
| --- | --- |
| `BossBarModule` | [Boss bars](../modules/boss-bars.md) |
| `CommandModule` | [Commands](../modules/commands.md) |
| `EntityModule` | [Entities](../modules/entities/README.md) |
| `ItemModule` | [Items](../modules/items/README.md) |
| `MenuModule` | [Menus](../modules/menus/README.md) |
| `NameTagModule` | [Nametags](../modules/nametags.md) |
| `ScoreboardModule` | [Scoreboard](../modules/scoreboard.md) |
| `TabModule` | [Tablist](../modules/tablist.md) |
| `TimerModule` | [Timers](../modules/timers/README.md) |
| `VisibilityModule` | [Visibility](../modules/visibility.md) |
| `UtilModule` | Internal (chat prompts, JSON adapters) |

Call `getModule` in or after your plugin's `onEnable`. Kiban sets its modules up in its own `onEnable`,
which runs before yours because your plugin depends on Kiban.

## Adapters

Most display modules don't take fixed content. You give them an **adapter**: an object with
methods that Kiban calls for each player, over and over, to get the current content.

```java
scoreboard.setAdapter(new ScoreboardAdapter() {
    @Override
    public String getTitle(Player player) {
        return "<gold><b>SAKI";
    }

    @Override
    public List<String> getScores(Player player) {
        return List.of("<yellow>Kills: <white>" + Stats.getKills(player)); // re-read every update
    }

    @Override
    public ScoreboardAnimation getAnimation() {
        return null;
    }
});
```

Because Kiban asks again on every update, you don't push changes yourself. Return the new value
and it shows up on the next update.

| Module | Adapter | How many |
| --- | --- | --- |
| Scoreboard | `ScoreboardAdapter` | One |
| Tablist | `TabAdapter` | One |
| Nametags | `NameTagAdapter` | One |
| Boss bars | `BossBarAdapter` | Many (global and per player) |
| Visibility | `VisibilityAdapter` | Many |
| Holograms | `HologramAdapter` | Many (placeholders) |

## Threading

{% hint style="danger" %}
The scoreboard, tablist and boss bar adapters are called from Kiban's own threads, **not** the
server's main thread. Don't change the world, inventories or entities in them. Read values you
already have, like cached stats or `player.getPing()`.
{% endhint %}

| Called on the main thread | Called on another thread |
| --- | --- |
| Menu and button methods | `ScoreboardAdapter` |
| Dialog methods | `TabAdapter` |
| `NameTagAdapter` | `BossBarAdapter` |
| Item and NPC click handlers | `PlayerTimerType.onTimerExpire` |
| Command methods (unless `async = true`) | Commands with `async = true` |

If you need to touch the world from another thread, schedule it back:

```java
Bukkit.getScheduler().runTask(plugin, () -> player.teleport(spawn));
```

## Text and colors

Every string Kiban shows (titles, lore, lines, messages) is parsed as
[MiniMessage](https://docs.advntr.dev/minimessage/format.html):

```java
"<gold><b>Title"                    // bold gold
"<gradient:#ff5555:#ffaa00>Fire"    // gradient
"<gray>Click <yellow>here</yellow>" // nested colors
```

To show text a player typed without it being parsed, escape it first with `ChatUtil.escape(text)`.
See [Chat utilities](../utilities/chat.md).

## Using modules in your own plugin

Kiban's module system is public, so your plugin can split its own features the same way. Extend
`KibanModule` and register it with a `ModuleHandler`:

```java
public class ShopModule extends KibanModule<ExamplePlugin> {

    @Override
    public void onEnable(ExamplePlugin plugin) {
        // set things up
    }

    @Override
    public void onDisable(ExamplePlugin plugin) {
    }

    @Override
    public List<Class<?>> getCommands() {
        return List.of(ShopCommands.class); // registered with the CommandModule for you
    }

    @Override
    public List<Listener> getListeners() {
        return List.of(new ShopListener()); // registered as Bukkit listeners for you
    }
}
```

```java
public class ExamplePlugin extends JavaPlugin {

    private final ModuleHandler<ExamplePlugin> modules = new ModuleHandler<>(this);

    @Override
    public void onEnable() {
        this.modules.registerModule(new ShopModule());
    }

    public <T extends KibanModule<ExamplePlugin>> T getModule(Class<T> type) {
        return this.modules.getModule(type);
    }
}
```

`registerModule` calls `onEnable`, then registers the module's commands, parameter adapters
(`getParameterAdapters`) and listeners. A module can only be registered once.

Each module also has its own config file. `getConfig()` loads `plugins/<YourPlugin>/module/<name>.yml`,
where `<name>` is the class name without `Module`, in lowercase (so `ShopModule` uses `module/shop.yml`).
If your jar contains a file at that path, Kiban copies it there the first time. Call `saveConfig()`
after you change it.
