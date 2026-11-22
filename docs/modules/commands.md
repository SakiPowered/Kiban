# Commands

The first parameter is the sender. Use `Player` for player-only commands. A space in a name makes
a sub-command.

```java
public class ExampleCommands {

    @Command(names = {"gamemode", "gm"}, permission = "example.gamemode")
    public static void gamemode(CommandSender sender,
                                @Parameter(name = "mode") GameMode mode,
                                @Parameter(name = "player", defaultValue = "self") Player target) {
        target.setGameMode(mode);
    }

    @Command(names = {"broadcast"}, permission = "example.broadcast")
    public static void broadcast(CommandSender sender,
                                 @Option({"s", "silent"}) boolean silent,
                                 @Parameter(name = "message", wildcard = true) String message) {
        Bukkit.broadcastMessage((silent ? "" : "[Broadcast] ") + message);
    }

    @Command(names = {"kit give"})
    public static void kitGive(Player player, @Parameter(name = "kit") Kit kit) {
        kit.give(player);
    }
}
```

```java
CommandModule commands = Kiban.getInstance().getModule(CommandModule.class);

commands.registerAdapter(Kit.class, new KitParameterAdapter());
commands.registerClass(ExampleCommands.class);
```

`commands.registerAll(this)` registers every command in your plugin's package instead.
