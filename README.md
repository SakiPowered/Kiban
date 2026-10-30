# Kiban

Kiban (基盤, "foundation") is a core library plugin for Spigot and Paper. It handles the
boilerplate most network plugins need, so your own plugins can stay focused on gameplay.

## Features

- Boss bars, including timed and countdown bars
- Annotation-based commands with sub-commands, flags and custom parameter types
- NPCs and holograms
- Hotbar items and item layouts
- Menus: normal, paginated, box and native dialogs
- nametags, with Lunar Client support
- Scoreboard
- Tablist
- Player timers and cooldowns
- Player visibility
- [MiniMessage](https://docs.advntr.dev/minimessage/format.html) support

## Supported versions

- 1.21.11
- 26.1
- 26.2

## Installing

### Building it yourself

You need Java 21, Maven and [BuildTools](https://www.spigotmc.org/wiki/buildtools/). The version
modules compile against full server jars, so run BuildTools once for each version first.

```bash
git clone https://github.com/SakiPowered/Kiban.git
cd Kiban
java -jar BuildTools.jar --rev 1.21.11 --remapped
java -jar BuildTools.jar --rev 26.1
java -jar BuildTools.jar --rev 26.2
mvn clean install
```

The plugin is built to `dist/target/Kiban.jar`. Put it in your server's `plugins` folder.

### Dependency

```xml
<dependency>
    <groupId>gg.saki.kiban</groupId>
    <artifactId>core</artifactId>
    <version>1.0-SNAPSHOT</version>
    <scope>provided</scope>
</dependency>
```

```yaml
depend: [Kiban]
```

Kiban is already on the server at runtime, so don't shade it into your jar.

## Usage

### Boss bars

```java
BossBarModule bossBars = Kiban.getInstance().getModule(BossBarModule.class);

bossBars.addAdapter(new BossBarAdapter() {
    @Override
    public String getTitle(Player player) {
        return "<aqua>Welcome, <white>" + player.getName();
    }
});

bossBars.addAdapter(player, new CountdownBossBarAdapter(30, TimeUnit.SECONDS) {
    @Override
    public String getTitle(Player player) {
        return "<red>Match starts in <white>" + this.getTimeLeft();
    }

    @Override
    public void onFinish() {
        Bukkit.broadcastMessage("The match has started!");
    }
});
```

### Commands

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

    @Command(names = "broadcast", permission = "example.broadcast")
    public static void broadcast(CommandSender sender,
                                 @Option({"s", "silent"}) boolean silent,
                                 @Parameter(name = "message", wildcard = true) String message) {
        Bukkit.broadcastMessage((silent ? "" : "[Broadcast] ") + message);
    }

    @Command(names = "kit give")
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

### Entities

NPCs and holograms are saved by default. Call `setPersistent(false)` on anything you spawn from
code on every startup.

```java
EntityModule entities = Kiban.getInstance().getModule(EntityModule.class);

NPC npc = new NPC(UUID.randomUUID(), "Shopkeeper", location) {
    @Override
    public void onRightClick(Player player) {
        new ShopMenu().open(player);
    }
};

npc.setPersistent(false);
npc.setSkinByUsername("Notch");
npc.setFaces(true);
npc.setGlow(true, ChatColor.GOLD);
npc.setEquipment(ItemPart.HAND, new ItemStack(Material.DIAMOND_SWORD));

entities.register(npc);
```

```java
Hologram hologram = new Hologram(UUID.randomUUID(), "spawn-info", location);

hologram.setPersistent(false);
hologram.addText("<gold><b>Welcome to Saki");
hologram.addText("<gray>There are <white>{online}</white> players online");
hologram.addItem(new ItemStack(Material.NETHER_STAR));
hologram.addButton("<green>[Click to play]", (player, action) -> player.performCommand("play"));

entities.register(hologram);

entities.addAdapter(player -> {
    HashMap<String, Object> placeholders = new HashMap<>();
    placeholders.put("{online}", Bukkit.getOnlinePlayers().size());
    return placeholders;
});
```

### Items

```java
public class ServerSelectorItem extends Item {

    @Override
    public ItemStack createItem(Player player) {
        return ItemBuilder.of(Material.COMPASS).name("<aqua>Server Selector").glow().build();
    }

    @Override
    public void onPlayerInteract(PlayerInteractEvent event) {
        new ServerSelectorMenu().open(event.getPlayer());
    }

    @Override
    public boolean isValid(Player player) {
        return true;
    }
}
```

```java
public class LobbyLayout extends ItemLayout {

    public LobbyLayout() {
        super(0, GameMode.ADVENTURE);
    }

    @Override
    public Map<Integer, Item> getItems() {
        Map<Integer, Item> items = new HashMap<>();

        items.put(0, new ServerSelectorItem());

        return items;
    }

    @Override
    public boolean isValid(Player player) {
        return true;
    }
}
```

```java
ItemModule items = Kiban.getInstance().getModule(ItemModule.class);

items.registerItem(new ServerSelectorItem());
items.setItemLayout(player.getUniqueId(), new LobbyLayout());
```

### Menus

#### Normal

```java
public class ProfileMenu extends Menu {

    @Override
    public String getTitle(Player player) {
        return "<dark_gray>Your Profile";
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(13, new Button() {
            @Override
            public ItemStack getItem(Player player) {
                return ItemBuilder.of(Material.PLAYER_HEAD).owner(player.getName()).name("<yellow>" + player.getName()).build();
            }

            @Override
            public void onClick(Player player, InventoryClickEvent event) {
                player.sendMessage("That's you!");
            }
        });

        return buttons;
    }
}
```

#### Paginated

```java
public class PlayerListMenu extends PaginatedMenu {

    @Override
    public String getTitle(Player player) {
        return "<dark_gray>Online Players";
    }

    @Override
    public Map<Integer, Button> getPagedButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();
        int index = 0;

        for (Player online : Bukkit.getOnlinePlayers()) {
            buttons.put(index++, Button.fromItem(ItemBuilder.of(Material.PLAYER_HEAD).owner(online.getName()).build()));
        }

        return buttons;
    }

    @Override
    public int getButtonsPerPage(Player player) {
        return 27;
    }
}
```

#### Box

A paginated menu in a framed five-row box.

```java
public class CosmeticsMenu extends BoxMenu {

    @Override
    public String getTitle(Player player) {
        return "<dark_gray>Cosmetics";
    }

    @Override
    public Map<Integer, Button> getPagedButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();
        int index = 0;

        for (Cosmetic cosmetic : Cosmetic.values()) {
            buttons.put(index++, Button.fromItem(cosmetic.getIcon()));
        }

        return buttons;
    }
}
```

#### Dialog

Uses the native dialog screen (1.21.6+).

```java
public class ReportDialog extends DialogMenu {

    @Override
    public String getTitle(Player player) {
        return "<red>Report a player";
    }

    @Override
    public List<DialogInput> getInputs(Player player) {
        return List.of(
                DialogInput.text("reason", "Reason", "", 256),
                DialogInput.toggle("anonymous", "Stay anonymous", false)
        );
    }

    @Override
    public List<DialogButton> getButtons(Player player) {
        return List.of(DialogButton.of("<green>Submit", (clicker, response) -> {
            Reports.create(clicker, response.getText("reason"), response.getBoolean("anonymous"));
            DialogMenu.close(clicker);
        }));
    }
}
```

```java
new ProfileMenu().open(player);
new PlayerListMenu().withBackMenu(new ProfileMenu()).open(player, 1);
new ReportDialog().open(player);
new ConfirmDialog("<red>Reset your stats?", Stats::reset).withBody("<gray>This cannot be undone.").open(player);
```

### Nametags

```java
NameTagModule nameTags = Kiban.getInstance().getModule(NameTagModule.class);

nameTags.setAdapter(new NameTagAdapter() {
    @Override
    public NameTagEntry getEntry(Player player, Player target) {
        if (target.hasPermission("rank.admin")) {
            return new NameTagEntry("admin", "<red>[Admin] ", "");
        }

        return new NameTagEntry("default", "<gray>", "", NameTagOption.SHOW_HEALTH);
    }

    @Override
    public List<String> getLunarEntry(Player player, Player target) {
        return List.of("<red>[Lunar Client]");
    }
});
```

Call `nameTags.updateAll(player)` when a nametag changes, like after a rank change.

### Scoreboard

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

### Tablist

The tablist is a 4 × 20 grid, with columns (`x`) 0–3 and rows (`y`) 0–19.

```java
TabModule tab = Kiban.getInstance().getModule(TabModule.class);

tab.setAdapter(new TabAdapter() {
    @Override
    public Table<Integer, Integer, TabSlot> getSlots(Player player) {
        Table<Integer, Integer, TabSlot> slots = HashBasedTable.create();

        slots.put(1, 0, new TabSlot("<gold><b>SAKI").skin(TabSkins.YELLOW));
        slots.put(0, 2, new TabSlot(player.getName()).skin(player).ping(player.getPing()));

        return slots;
    }

    @Override
    public List<String> getHeader(Player player) {
        return List.of("<gold><b>Saki Network");
    }

    @Override
    public List<String> getFooter(Player player) {
        return List.of("<gray>saki.gg");
    }
});
```

### Timers

Durations are in milliseconds.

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
        player.sendMessage(ChatColor.RED + "You are now in combat.");
    }

    @Override
    public void onTimerRemove(Player player) {
    }

    @Override
    public void onTimerExpire(Player player) {
        player.sendMessage(ChatColor.GREEN + "You are no longer in combat.");
    }
}
```

```java
TimerModule timers = Kiban.getInstance().getModule(TimerModule.class);
CombatTimer combat = new CombatTimer();

timers.register(combat, this);

timers.addTimer(player, combat);
timers.hasTimer(player, combat);
timers.getRemaining(player, combat);
timers.removeTimer(player, combat);
```

### Visibility

```java
public class VanishVisibilityAdapter implements VisibilityAdapter {

    @Override
    public boolean isAbleToSee(Player player, Player target) {
        if (Vanish.isVanished(target)) {
            return player.hasPermission("staff.seevanished");
        }

        return true;
    }
}
```

```java
VisibilityModule visibility = Kiban.getInstance().getModule(VisibilityModule.class);

visibility.addAdapter(new VanishVisibilityAdapter());
visibility.updateAll(player);
```

## License

Kiban is released under the [MIT License](LICENSE).
