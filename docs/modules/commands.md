---
description: Annotation-based commands with sub-commands, flags, tab completion and custom argument types.
icon: terminal
---

# Commands

Write a method, add `@Command`, and Kiban handles the rest: registering it, parsing the
arguments, tab completion, permissions and the usage message. You don't need to touch `plugin.yml`.

## Your first command

```java
public class HealCommand {

    @Command(names = {"heal"}, permission = "example.heal", description = "Heal a player")
    public static void heal(CommandSender sender,
                            @Parameter(name = "player", defaultValue = PlayerParameterAdapter.SELF_KEY_WORD) Player target) {
        target.setHealth(target.getMaxHealth());
        ChatUtil.send(sender, "<green>Healed " + target.getName() + ".");
    }
}
```

Register the class in your plugin's `onEnable`:

```java
CommandModule commands = Kiban.getInstance().getModule(CommandModule.class);

commands.registerClass(HealCommand.class);
```

Now `/heal` heals yourself and `/heal Notch` heals Notch.

### The rules

* The method must be `static`, or the class must have a `public static` field called `INSTANCE`.
* The **first parameter is the sender**. Use `CommandSender` to let the console run it, or `Player` to make it in-game only.
* Every other parameter needs `@Parameter` or `@Option`.

## @Command

| Field | Default | What it does |
| --- | --- | --- |
| `names` | required | The command name and its aliases. A space makes a sub-command |
| `permission` | none | The permission needed. Empty means anyone can run it |
| `description` | none | Shown in the usage message and in `/help` |
| `async` | `false` | Run the method off the main thread |
| `hidden` | `false` | Players without permission get "Unknown command" instead of "No permission" |
| `disabled` | `false` | Turn the command off. Operators can still run it |

## Sub-commands

A space in a name makes a sub-command. Commands that share a first word are grouped:

```java
public class PartyCommands {

    @Command(names = {"party create"}, description = "Create a party")
    public static void create(Player player) {
        Parties.create(player);
    }

    @Command(names = {"party invite"}, description = "Invite a player")
    public static void invite(Player player, @Parameter(name = "player") Player target) {
        Parties.invite(player, target);
    }

    @Command(names = {"party leave", "party quit"}, description = "Leave your party")
    public static void leave(Player player) {
        Parties.leave(player);
    }
}
```

Running `/party` on its own lists every sub-command the sender can use, with its arguments and description.

## @Parameter

| Field | Default | What it does |
| --- | --- | --- |
| `name` | required | The name shown in the usage message |
| `defaultValue` | none (required) | The value to use when the argument is left out. Setting this makes the argument optional |
| `wildcard` | `false` | Take the rest of the line, spaces included. Use it on the last parameter |
| `tabCompleteFlags` | none | Extra flags passed to the type's tab completer |

Required arguments are shown as `<name>` in the usage message, and optional ones as `[name]`.

```java
@Command(names = {"broadcast", "bc"}, permission = "example.broadcast")
public static void broadcast(CommandSender sender, @Parameter(name = "message", wildcard = true) String message) {
    Bukkit.broadcast(ChatUtil.translate("<gold>[Broadcast] <white>" + message));
}

@Command(names = {"give"}, permission = "example.give")
public static void give(Player player,
                        @Parameter(name = "item") ItemStack item,
                        @Parameter(name = "amount", defaultValue = "1") int amount) {
    item.setAmount(amount);
    player.getInventory().addItem(item);
}
```

### Defaulting to the sender

For a `Player` parameter, use `PlayerParameterAdapter.SELF_KEY_WORD` as the default to fall back
to the player who ran the command:

```java
@Parameter(name = "player", defaultValue = PlayerParameterAdapter.SELF_KEY_WORD) Player target
```

If the console runs it without naming a player, it gets the usage message.

{% hint style="warning" %}
Use the constant, not `"self"`. A default of `"self"` looks for a player named *self*.
{% endhint %}

### Toggling game mode

`GameModeParameterAdapter.TOGGLE_KEY_WORD` as a default switches between creative and survival:

```java
@Command(names = {"gamemode", "gm"}, permission = "example.gamemode")
public static void gamemode(Player player,
                            @Parameter(name = "mode", defaultValue = GameModeParameterAdapter.TOGGLE_KEY_WORD) GameMode mode,
                            @Parameter(name = "player", defaultValue = PlayerParameterAdapter.SELF_KEY_WORD) Player target) {
    target.setGameMode(mode);
}
```

## @Option

An option is a flag like `-s` that can go anywhere in the command. The parameter must be a `boolean`.

| Field | Default | What it does |
| --- | --- | --- |
| `value` | required | The flag names, without the dash |
| `description` | none | Shown when hovering the flag in the usage message |
| `permission` | none | The permission needed to use the flag |
| `defaultValue` | `false` | The value for senders who don't have the permission |

```java
@Command(names = {"kick"}, permission = "example.kick")
public static void kick(CommandSender sender,
                        @Option(value = {"s", "silent"}, description = "Don't announce it") boolean silent,
                        @Parameter(name = "player") Player target,
                        @Parameter(name = "reason", defaultValue = "Kicked", wildcard = true) String reason) {
    target.kick(ChatUtil.translate("<red>" + reason));

    if (!silent) {
        Bukkit.broadcast(ChatUtil.translate("<yellow>" + target.getName() + " was kicked."));
    }
}
```

`/kick Notch Spamming -s` and `/kick -silent Notch Spamming` both work.

## Built-in types

| Type | Accepts | Tab completes |
| --- | --- | --- |
| `String` | Any word (or the rest of the line with `wildcard`) | No |
| `int` / `Integer` | Whole numbers | No |
| `long` | A **duration** like `30s`, `5m`, `1h30m` or `2d`, as milliseconds. `perm` gives `0` | No |
| `float`, `double` | Decimal numbers | No |
| `boolean` | `true`/`false`, `yes`/`no`, `on`/`off` | Yes |
| `Player` | An online player the sender can see | Yes |
| `World` | A world name | Yes |
| `GameMode` | `survival`, `s`, `0`, `creative`, `c`, `1`, `adventure`, `a`, `spectator`, `spec`… | Yes |
| `ItemStack` | An item name | Yes |
| `EntityType` | An entity type | Yes |
| `Enchantment` | An enchantment | Yes |
| `PotionEffectType` | A potion effect | Yes |
| `Sound` | A sound | Yes |

Durations use these units: `y` (years), `M` (months), `w`, `d`, `h`, `m` and `s`.

By default the `Player` type only tab completes players the sender can see. Add
`tabCompleteFlags = PlayerParameterAdapter.IGNORE_HIDDEN_FLAG` to list everyone.

## Custom types

Implement `ParameterAdapter` to accept your own objects as arguments:

```java
public class KitParameterAdapter implements ParameterAdapter<Kit> {

    @Override
    public Kit transform(CommandSender sender, String source) {
        Kit kit = Kits.getByName(source);

        if (kit == null) {
            ChatUtil.send(sender, "<red>No kit named \"" + ChatUtil.escape(source) + "\".");
            return null; // returning null stops the command
        }

        return kit;
    }

    @Override
    public List<String> tabComplete(Player player, Set<String> flags, String source) {
        return Kits.getAll().stream()
                .map(Kit::getName)
                .filter(name -> name.toLowerCase().startsWith(source.toLowerCase()))
                .toList();
    }
}
```

Register the adapter **before** any command class that uses it:

```java
commands.registerAdapter(Kit.class, new KitParameterAdapter());
commands.registerClass(KitCommands.class);
```

```java
@Command(names = {"kit"})
public static void kit(Player player, @Parameter(name = "kit") Kit kit) {
    kit.give(player);
}
```

| Method | Required | What it does |
| --- | --- | --- |
| `transform(sender, source)` | yes | Turn the text into your object. Return `null` after sending an error |
| `tabComplete(player, flags, source)` | yes | Suggestions for what the player has typed so far |
| `ensureAsync()` | no | Return `true` if `transform` is slow (like a database lookup). The command must then use `async = true` |
| `intercept(sender, value)` | no | Return `true` to stop and show the usage message |

## Filters

A filter checks every argument of every command before it's parsed. Return `true` to block it:

```java
commands.registerFilter(new Filter() {
    @Override
    public boolean filters(CommandSender sender, String message) {
        if (message.contains("${")) {
            ChatUtil.send(sender, "<red>That isn't allowed.");
            return true;
        }

        return false;
    }
});
```

## Registering many classes

```java
commands.registerClass(HealCommand.class);                  // one class
commands.registerAll(this);                                 // every class in your plugin's package
commands.registerPackage(this, "com.example.commands");     // every class in a package
```

## Async commands

Use `async = true` for commands that do slow work like database queries:

```java
@Command(names = {"stats"}, async = true)
public static void stats(Player player, @Parameter(name = "player", defaultValue = PlayerParameterAdapter.SELF_KEY_WORD) Player target) {
    PlayerStats stats = Database.loadStats(target.getUniqueId()); // fine, we're off the main thread
    ChatUtil.send(player, "<yellow>Kills: <white>" + stats.getKills());
}
```

{% hint style="danger" %}
Async commands run off the main thread. Don't change the world, inventories or entities in them
without scheduling back with `Bukkit.getScheduler().runTask(...)`.
{% endhint %}

## Built-in commands

Kiban registers these for [timers](timers/README.md):

| Command | Permission |
| --- | --- |
| `/timer add <timer> <duration> [player]` (or `/timer set`) | `kiban.command.timer.add` |
| `/timer remove <timer> [player]` | `kiban.command.timer.remove` |
| `/customtimer create <name> <duration> <text...>` | `kiban.command.customtimer.create` |
| `/customtimer delete <name>` | `kiban.command.customtimer.delete` |
| `/customtimer list` | `kiban.command.customtimer.list` |
