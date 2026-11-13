# Kiban

Kiban (基盤, "foundation") is a core library plugin for Paper. It handles the
boilerplate most network plugins need, so your own plugins can stay focused on gameplay.

## Features

- Boss bars, including timed and countdown bars
- Annotation-based commands with sub-commands, flags and custom parameter types
- NPCs and holograms
- Hotbar items and item layouts
- Menus: normal, paginated, box and native dialogs
- Nametags, with Lunar Client (Apollo) support
- Scoreboard
- Tablist
- Player timers and cooldowns
- Player visibility
- [MiniMessage](https://docs.advntr.dev/minimessage/format.html) support

## Supported versions

- 1.21.11
- 26.1
- 26.2

Paper only. Spigot is not supported.

## Installing

### Building it yourself

You need Java 21, Maven and [BuildTools](https://www.spigotmc.org/wiki/buildtools/). Each version
module compiles against its own server jar, so run BuildTools once for each version first.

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
npc.setGlow(true, NamedTextColor.GOLD);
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

#### Animations

NPCs can play particle animations, one of each type for every `NamedTextColor`. They are saved by name, like `HALO_GOLD`.

| Animation | Looks like |
| --- | --- |
| `RINGS` | Two orbs circling the waist in opposite directions |
| `HELIX` | Four orbs spiralling up and down the body |
| `HALO` | A spinning ring floating above the head |
| `VORTEX` | Three arms spiralling up from the feet, widening like a tornado |
| `PULSE` | A shockwave ring bursting out along the ground |
| `ATOM` | Three electrons on tilted orbits around the body |
| `CROWN` | A band above the head with spikes rising and falling in a wave |
| `AURA` | Sparks flickering at random around the body |
| `WINGS` | A pair of flapping wings on the back |

```java
npc.getAnimations().add(new HaloAnimation(NamedTextColor.GOLD));
npc.getAnimations().add(entities.getAnimationByName("WINGS_AQUA"));
```

To add your own, extend `ParticleAnimation`, place dust in `draw` and register it with `entities.registerAnimation` before your entities load:

```java
public class SquareAnimation extends ParticleAnimation {

    public SquareAnimation(NamedTextColor color) {
        super("SQUARE", "Square", color);
    }

    @Override
    public void draw(Entity entity, Location location, int tick) {
        double size = 0.6;
        double t = (tick % 40) / 40.0 * 4;

        int side = (int) t;
        double along = (t - side) * 2 * size - size;

        double x = side == 0 ? along : side == 1 ? size : side == 2 ? -along : -size;
        double z = side == 0 ? -size : side == 1 ? along : side == 2 ? size : -along;

        this.dust(this.offset(location, x, 0.1, z));
    }
}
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
            buttons.put(index++, new ItemButton(ItemBuilder.of(Material.PLAYER_HEAD).owner(online.getName()).build()));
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
            buttons.put(index++, new ItemButton(cosmetic.getIcon()));
        }

        return buttons;
    }
}
```

#### Buttons

Every button extends `Button` and returns its item from `getItem`. It can override:
- `onClick` to handle clicks.
- `isRefresh` to redraw the menu after a click.
- `isAllowedToInteract` to let the player take or place the item.

Call `queueUpdate(player)` to redraw the menu on the next tick. `new ItemButton(item)` makes a button that only shows an item, and `Button.EMPTY` is an empty slot.

| Button | Does |
| --- | --- |
| `BackButton` | Reopens another menu (on the same page for a `PaginatedMenu`) |
| `NumberButton` | Turns the click type into an amount: left +1, right −1, shift-left +10, shift-right −10, middle +5, or your own amounts |
| `EditButton<T>` | Tests a `BiPredicate<T, ClickType>` and starts a conversation if it returns `false` |
| `LoadingButton` | Runs a task off the main thread with `execute`, showing a *Loading...* item until it finishes |
| `ListButton<T>` | Scrollable list in the item's lore. Left/right click scrolls, shift-left adds and shift-right deletes (after a confirm menu) |
| `CountdownButton` | Animated number head (1–3) for countdowns |
| `ConfirmMenu.ConfirmButton` | The confirm/cancel buttons used by `ConfirmMenu` |

```java
public class ShopMenu extends Menu {

    private int amount = 1;

    @Override
    public String getTitle(Player player) {
        return "<dark_gray>Shop";
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(0, new BackButton(new ProfileMenu()));

        buttons.put(4, new ItemButton(ItemBuilder.of(Material.EMERALD).name("<green>Balance: " + Economy.get(player)).build()));

        buttons.put(11, new NumberButton() {
            @Override
            public ItemStack getItem(Player player) {
                return ItemBuilder.of(Material.PAPER)
                        .name("<yellow>Amount: " + ShopMenu.this.amount)
                        .lore("<gray>Left/right click: +1/-1", "<gray>Shift click: +10/-10", "<gray>Middle click: +5")
                        .build();
            }

            @Override
            public void onClick(Player player, InventoryClickEvent event, Number amount) {
                ShopMenu.this.amount = Math.max(1, ShopMenu.this.amount + amount.intValue());
            }

            @Override
            public boolean isRefresh(Player player) {
                return true;
            }
        });

        buttons.put(13, new LoadingButton(this, 20L) {
            @Override
            public ItemStack getLoadedItem(Player player) {
                return ItemBuilder.of(Material.DIAMOND).name("<aqua>Buy " + ShopMenu.this.amount + " diamonds").build();
            }

            @Override
            public void onLoadedClick(Player player, InventoryClickEvent event) {
                this.execute(player, () -> Shop.buy(player, Material.DIAMOND, ShopMenu.this.amount)); // runs async
            }

            @Override
            public void onLoadingClick(Player player, InventoryClickEvent event) {
                player.sendMessage("Still buying...");
            }
        });

        buttons.put(15, new EditButton<>(player, "name", ItemBuilder.of(Material.NAME_TAG).name("<gold>Rename shop").build(),
                (target, click) -> click != ClickType.LEFT, // returning false starts the prompt
                new InputPrompt(name -> Shop.rename(player, name))
                        .withText(EzPrompt.NAME_PROMPT)
                        .withLimit(48)) {});

        buttons.put(22, new CountdownButton("<green>Restocking", 3));

        return buttons;
    }
}
```

`EditButton` starts its prompt when the predicate returns `false`. The prompt reads the player's next chat message, and the menu they had open reopens afterwards.

`ListButton` shows a window of `length` entries around the selected one and cuts each entry's text at `characterLimit` characters. `addItem` and `removeItem` return the task to run while the button shows *Loading...*.

```java
public class HomesButton extends ListButton<Home> {

    private final Player owner;

    public HomesButton(Menu menu, Player owner) {
        super(menu, 5, 24); // show 5 entries, cut text at 24 characters
        this.owner = owner;
    }

    @Override public List<Home> getList() { return Homes.get(this.owner); }
    @Override public Runnable addItem(Home home, Player player) { return () -> Homes.add(player, home); }
    @Override public Runnable removeItem(Home home, Player player) { return () -> Homes.remove(player, home); }
    @Override public boolean isModifiable() { return true; }

    @Override
    public void startAddPrompt(Player player, Callback<Home> callback) {
        new InputPrompt(name -> callback.callback(new Home(name, player.getLocation())))
                .withText("<green>Name your home.")
                .start(player);
    }

    @Override
    public Pair<String, String> getTextFormat(Home home) {
        return Pair.of(home.getName(), "<gray>(" + home.getWorld() + ")"); // text (cut at the limit), suffix
    }

    @Override public ItemStack getItemStack(Player player) { return ItemBuilder.of(Material.RED_BED).name("<yellow>Homes").build(); }
    @Override public List<String> getDescription(Player player) { return List.of("<gray>Your saved homes:"); }
    @Override public List<String> getEmptyDescription(Player player) { return List.of("<gray>You have no homes."); }
}
```

Confirm menu (confirm on the left, cancel on the right). Either button reopens the backup menu, or closes the menu if there is none, and the predicate only runs on confirm:

```java
new ConfirmMenu("<red>Delete your island?", confirmed -> {
    Islands.delete(player);
    return true;
}, new ProfileMenu()) {}.open(player);
```

#### Dialog

Uses the native dialog screen (1.21.6+).

A dialog has a title, an optional body, inputs, buttons, and optional exit and confirm buttons.
Return `null` from `getExitButton` to remove the default Close button.

**Buttons** apply as soon as they are clicked:

| Button | Does |
| --- | --- |
| `DialogActionButton` | Runs an action, optionally reading the input values from the `DialogResponse` |
| `DialogOpenButton` | Opens another `DialogMenu` (and lists its buttons in the tooltip) or inventory `Menu` |
| `DialogCloseButton` | Closes the dialog |
| `DialogToggleButton` | Flips a setting on/off and refreshes the dialog |
| `DialogCycleButton<T>` | Cycles a setting through a list of options and refreshes the dialog |

**Inputs** are read when the player clicks any button. The client does not tell the server when an input changes, so each input's `onChange` fires on the next button click, before that button's `onClick`.
Refreshing the dialog keeps what the player entered, while `open` starts from `getInitial` again.

| Input | Value | Options |
| --- | --- | --- |
| `DialogTextInput` | `String` | `getMaxLength`, `getMaxLines` |
| `DialogToggleInput` | `Boolean` | |
| `DialogSliderInput` | `Float` | `getMin`, `getMax`, `getStep`, `getFormat` |
| `DialogOptionsInput` | `String` (option id) | `getOptions` (id → label, use a `LinkedHashMap`) |

Every input also has `getLabel`, `getInitial`, `getWidth`, `onChange` and `isRefresh` (redraw the dialog when its value changes).

```java
public class SettingsDialog extends DialogMenu {

    @Override
    public String getTitle(Player player) {
        return "<gold>Settings";
    }

    @Override
    public List<String> getBody(Player player) {
        return List.of("<gray>Change how the server behaves for you.");
    }

    @Override
    public List<DialogInput<?>> getInputs(Player player) {
        return List.of(
                new DialogTextInput("nickname") {
                    public String getLabel(Player player) { return "Nickname"; }
                    public String getInitial(Player player) { return Settings.getNickname(player); }
                    public int getMaxLength(Player player) { return 16; }
                    public void onChange(Player player, String value) { Settings.setNickname(player, value); }
                },
                new DialogToggleInput("messages") {
                    public String getLabel(Player player) { return "Private messages"; }
                    public Boolean getInitial(Player player) { return Settings.isMessages(player); }
                    public void onChange(Player player, Boolean value) { Settings.setMessages(player, value); }
                },
                new DialogSliderInput("view_distance") {
                    public String getLabel(Player player) { return "View distance"; }
                    public float getMin(Player player) { return 2; }
                    public float getMax(Player player) { return 16; }
                    public Float getInitial(Player player) { return (float) Settings.getViewDistance(player); }
                    public void onChange(Player player, Float value) { Settings.setViewDistance(player, value.intValue()); }
                },
                new DialogOptionsInput("language") {
                    public String getLabel(Player player) { return "Language"; }
                    public Map<String, String> getOptions(Player player) {
                        Map<String, String> options = new LinkedHashMap<>();
                        options.put("en", "English");
                        options.put("es", "Español");
                        return options;
                    }
                    public String getInitial(Player player) { return Settings.getLanguage(player); }
                    public void onChange(Player player, String value) { Settings.setLanguage(player, value); }
                }
        );
    }

    @Override
    public List<DialogButton> getButtons(Player player) {
        return List.of(
                new DialogToggleButton() {
                    public String getName(Player player) { return "Fly"; }
                    public boolean isEnabled(Player player) { return player.getAllowFlight(); }
                    public void setEnabled(Player player, boolean enabled) { player.setAllowFlight(enabled); }
                    public List<String> getDescription(Player player) { return List.of("<gray>Fly around the lobby."); }
                },
                new DialogCycleButton<GameMode>() {
                    public String getName(Player player) { return "Game mode"; }
                    public List<GameMode> getOptions(Player player) { return List.of(GameMode.SURVIVAL, GameMode.ADVENTURE); }
                    public GameMode getSelected(Player player) { return player.getGameMode(); }
                    public void setSelected(Player player, GameMode mode) { player.setGameMode(mode); }
                },
                new DialogActionButton("<aqua>Reset stats", (Player clicker) ->
                        new ConfirmDialog("<red>Reset your stats?", Stats::reset)
                                .withBody("<gray>This cannot be undone.")
                                .withBack(this)
                                .open(clicker),
                        "<gray>Wipe your kills and deaths."),
                new DialogActionButton("<yellow>Print values", (clicker, response) ->
                        clicker.sendMessage("Nickname: " + response.getText("nickname")
                                + ", messages: " + response.getBoolean("messages")
                                + ", view distance: " + response.getNumber("view_distance"))),
                new DialogOpenButton("<green>Profile", new ProfileDialog(), "<gray>View your profile."),
                new DialogOpenButton("<green>Cosmetics", new CosmeticsMenu())
        );
    }

    @Override
    public DialogButton getExitButton(Player player) {
        return new DialogCloseButton("<red>Done"); // or null for no exit button
    }

    @Override
    public int getColumns(Player player) {
        return 2;
    }
}
```

Ready-made dialogs:

```java
new ConfirmDialog("<red>Reset your stats?", Stats::reset)
        .withBody("<gray>This cannot be undone.")
        .withBack(new SettingsDialog()) // reopened after confirm or cancel, otherwise the dialog closes
        .open(player);

new TextInputDialog() {
    public String getTitle(Player player) { return "<gold>Rename"; }
    public String getLabel(Player player) { return "New name"; }
    public void onConfirm(Player player, String text) { Pets.rename(player, text); }
}.open(player);
```

```java
new ProfileMenu().open(player);
new PlayerListMenu().withBackMenu(new ProfileMenu()).open(player, 1);
new SettingsDialog().open(player);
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

#### Animated titles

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
        ChatUtil.send(player, "<red>You are now in combat.");
    }

    @Override
    public void onTimerRemove(Player player) {
    }

    @Override
    public void onTimerExpire(Player player) {
        ChatUtil.send(player, "<green>You are no longer in combat.");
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
