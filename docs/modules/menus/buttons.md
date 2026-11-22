---
description: Every button type, what it does and how to use it.
icon: hand-pointer
---

# Buttons

Every slot in a [menu](README.md) holds a button. Kiban comes with these:

| Button | Does |
| --- | --- |
| [`Button`](#button) | The base class. Show any item and handle clicks yourself |
| [`ItemButton`](#itembutton) | Shows an item, with an optional click handler |
| [`BackButton`](#backbutton) | Reopens another menu |
| [`NumberButton`](#numberbutton) | Turns each click type into an amount, like +1 or −10 |
| [`LoadingButton`](#loadingbutton) | Runs a slow task off the main thread and shows *Loading...* meanwhile |
| [`ListButton`](#listbutton) | A scrollable list in the item's lore, with add and delete |
| [`EditButton`](#editbutton) | Starts a chat prompt when clicked |
| [`CountdownButton`](#countdownbutton) | An animated "Starting..." item |
| [`PaginatedButton`](#paginatedbutton) | The page arrows in a `PaginatedMenu` |
| [`ConfirmMenu.ConfirmButton`](#confirmbutton) | The confirm and cancel blocks in a `ConfirmMenu` |

There are two constants too:

* `Button.EMPTY`: an empty slot.
* `Button.BAR` and `Menu.LINE`: gray strikethrough lines to separate lore sections.

## Button

Extend `Button` for anything custom. Only `getItem` is required.

| Method | Default | What it does |
| --- | --- | --- |
| `getItem(player)` | required | The item to show |
| `onClick(player, event)` | nothing | Runs when the player clicks the button |
| `isRefresh(player)` | `false` | Redraw the menu after a click |
| `isAllowedToInteract(player)` | `false` | Let the player pick up or place the item |
| `queueUpdate(player)` | | Marks the player's open menu as changed, so the next redraw updates every button |

```java
public class TeleportButton extends Button {

    private final Location location;
    private final String name;

    public TeleportButton(String name, Location location) {
        this.name = name;
        this.location = location;
    }

    @Override
    public ItemStack getItem(Player player) {
        return ItemBuilder.of(Material.ENDER_PEARL)
                .name("<aqua>" + this.name)
                .lore(Button.BAR, "<gray>Click to teleport.", Button.BAR)
                .build();
    }

    @Override
    public void onClick(Player player, InventoryClickEvent event) {
        player.closeInventory();
        player.teleport(this.location);
    }
}
```

`event.getClick()` tells you how they clicked, so one button can do different things:

```java
@Override
public void onClick(Player player, InventoryClickEvent event) {
    switch (event.getClick()) {
        case LEFT -> Party.invite(player, this.target);
        case RIGHT -> Party.kick(player, this.target);
        case SHIFT_LEFT -> Party.promote(player, this.target);
        default -> {}
    }
}
```

## ItemButton

Shows a fixed item. Use it for icons and decoration, or pass a click handler for simple actions.

```java
// Just an icon
buttons.put(4, new ItemButton(ItemBuilder.of(Material.EMERALD).name("<green>Balance: 500").build()));

// With a click handler
buttons.put(22, new ItemButton(ItemBuilder.of(Material.BARRIER).name("<red>Close").build(), event -> {
    event.getWhoClicked().closeInventory();
    return true;
}));
```

The handler is a `Predicate<InventoryClickEvent>`. Its return value is ignored, so return `true`.

## BackButton

A red bed named **Back** that reopens the menu you give it. For a `PaginatedMenu`, it reopens it on the page it was on.

```java
buttons.put(0, new BackButton(new ProfileMenu()));
```

It calls the current menu's `onClose` before switching. `PaginatedMenu.withBackMenu` adds one for you.

## NumberButton

Turns the click type into a number and passes it to your `onClick`. Use it for amounts, prices and settings.

| Click | Default amount |
| --- | --- |
| Left | +1 |
| Right | −1 |
| Middle | +5 |
| Shift + left | +10 |
| Shift + right | −10 |
| Any other click | 0 |

```java
public class AmountMenu extends Menu {

    private int amount = 1;

    @Override
    public String getTitle(Player player) {
        return "<dark_gray>Choose an amount";
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(13, new NumberButton() {
            @Override
            public ItemStack getItem(Player player) {
                return ItemBuilder.of(Material.PAPER)
                        .name("<yellow>Amount: <white>" + AmountMenu.this.amount)
                        .lore(
                                "<gray>Left/right click: <white>+1/-1",
                                "<gray>Shift click: <white>+10/-10",
                                "<gray>Middle click: <white>+5"
                        )
                        .build();
            }

            @Override
            public void onClick(Player player, InventoryClickEvent event, Number amount) {
                AmountMenu.this.amount = Math.max(1, AmountMenu.this.amount + amount.intValue());
                this.queueUpdate(player);
            }

            @Override
            public boolean isRefresh(Player player) {
                return true;
            }
        });

        return buttons;
    }
}
```

To use your own amounts, pass them in this order: left, right, middle, shift-left, shift-right, shift-middle.

```java
new NumberButton(0.5, -0.5, 1, 5, -5, 0) { ... }
```

## LoadingButton

For actions that take time, like a database call or a web request. Call `execute` with the task:

1. The task runs **off the main thread**.
2. Meanwhile the button shows a bedrock *Loading...* item with animated dots.
3. When the task is done, Kiban waits `await` ticks, then shows the normal item again.

Implement three methods:

| Method | What it does |
| --- | --- |
| `getLoadedItem(player)` | The item when nothing is running |
| `onLoadedClick(player, event)` | A click while nothing is running. Call `execute` here |
| `onLoadingClick(player, event)` | A click while the task is still running |

The constructor takes the menu the button is in and the `await` delay in ticks.

```java
buttons.put(13, new LoadingButton(this, 20L) {
    @Override
    public ItemStack getLoadedItem(Player player) {
        return ItemBuilder.of(Material.DIAMOND).name("<aqua>Claim daily reward").build();
    }

    @Override
    public void onLoadedClick(Player player, InventoryClickEvent event) {
        this.execute(player, () -> Rewards.claimDaily(player.getUniqueId())); // runs async
    }

    @Override
    public void onLoadingClick(Player player, InventoryClickEvent event) {
        player.sendMessage("Still claiming...");
    }
});
```

{% hint style="warning" %}
The task runs off the main thread. Don't change the world or inventories in it. Schedule that
back with `Bukkit.getScheduler().runTask(...)`.
{% endhint %}

`isCompleted()` tells you whether the button is idle, and `menu.getPendingButtons()` returns every loading button that's still busy.

## ListButton

A scrollable list inside the item's lore. The selected entry is green, and entries outside the
window are summed up as *N more..*.

| Click | Does |
| --- | --- |
| Left | Select the next entry (wraps to the top) |
| Right | Select the previous entry |
| Shift + left | Add an entry (if `isModifiable`) |
| Shift + right | Delete the selected entry, after a confirm menu (if `isModifiable`) |

`ListButton` extends [`LoadingButton`](#loadingbutton), so adding and deleting run off the main
thread and show *Loading...* until they finish.

The constructor takes the menu, how many entries to show at once (`length`) and the most
characters to show per entry (`characterLimit`).

| Method | What it does |
| --- | --- |
| `getList()` | The entries, read every redraw |
| `getTextFormat(item)` | A `Pair` of the entry's text (cut at `characterLimit`) and a suffix |
| `isModifiable()` | Allow adding and deleting |
| `startAddPrompt(player, callback)` | Ask the player for a new entry, then call `callback.callback(entry)` |
| `addItem(item, player)` | Returns the task that saves a new entry |
| `removeItem(item, player)` | Returns the task that deletes an entry |
| `getItemStack(player)` | The base item. The list is added to its lore |
| `getDescription(player)` | Lore above the list |
| `getEmptyDescription(player)` | Lore when the list is empty |
| `getExtraDescription(player)` | Optional lore below the controls |
| `getSelectedItem()` | The selected entry, or `null` |

```java
public class HomesButton extends ListButton<Home> {

    private final Player owner;

    public HomesButton(Menu menu, Player owner) {
        super(menu, 5, 24); // show 5 entries, cut text at 24 characters
        this.owner = owner;
    }

    @Override
    public List<Home> getList() {
        return Homes.get(this.owner);
    }

    @Override
    public Pair<String, String> getTextFormat(Home home) {
        return Pair.of(home.getName(), "<gray>(" + home.getWorld() + ")");
    }

    @Override
    public boolean isModifiable() {
        return true;
    }

    @Override
    public void startAddPrompt(Player player, Callback<Home> callback) {
        new InputPrompt(name -> callback.callback(new Home(name, player.getLocation())))
                .withText("<green>Type a name for your home.")
                .withLimit(16)
                .start(player);
    }

    @Override
    public Runnable addItem(Home home, Player player) {
        return () -> Homes.add(player, home);
    }

    @Override
    public Runnable removeItem(Home home, Player player) {
        return () -> Homes.remove(player, home);
    }

    @Override
    public ItemStack getItemStack(Player player) {
        return ItemBuilder.of(Material.RED_BED).name("<yellow>Homes").build();
    }

    @Override
    public List<String> getDescription(Player player) {
        return List.of("<gray>Your saved homes:");
    }

    @Override
    public List<String> getEmptyDescription(Player player) {
        return List.of("<gray>You have no homes.");
    }
}
```

The lore ends up looking like this:

```
Homes

Your saved homes:
1. Base (world)
2. Farm (world)
3. Nether hub (world_nether)

Shift Left click to add a item
Shift Right click to delete a item
Left and right click to scroll
```

## EditButton

Starts a [chat prompt](../../utilities/prompts.md) when clicked. You give it:

* the object being edited,
* a name for what is being edited,
* the item to show,
* a predicate run on each click. Return `false` to start the prompt, or `true` to handle the click yourself,
* the prompt.

```java
buttons.put(15, new EditButton<>(shop, "name",
        ItemBuilder.of(Material.NAME_TAG).name("<gold>Rename shop").lore("<gray>Click to rename.").build(),
        (target, click) -> false, // every click starts the prompt
        new InputPrompt(name -> shop.setName(name))
                .withText(EzPrompt.NAME_PROMPT)
                .withLimit(48)) {});
```

The prompt closes the menu, reads the player's next chat message, and reopens the menu afterwards.

Use the predicate to only prompt on some clicks:

```java
(target, click) -> {
    if (click == ClickType.RIGHT) {
        target.resetName(); // right click resets instead
        return true;        // handled, no prompt
    }

    return false; // left click prompts
}
```

## CountdownButton

A player head named after your text, with dots that animate (`Starting.`, `Starting..`, `Starting...`).
Use it while something is about to begin.

```java
buttons.put(22, new CountdownButton("<green>Starting", 3));
```

{% hint style="info" %}
The second argument (1 to 3) is meant to pick a wooden number head, but the texture isn't
applied yet, so every number shows a plain head.
{% endhint %}

Put it in a menu with [auto-refresh](README.md#auto-refresh) on so the dots move.

## PaginatedButton

The previous and next page arrows that a [`PaginatedMenu`](README.md#paginatedmenu) adds for you.
They are blue carpet with the target page number, and gray carpet on the first or last page. You
won't usually create these yourself. Move them with `getPageSlots()`.

## ConfirmButton

The green and red wool that a [`ConfirmMenu`](README.md#confirmmenu) fills its blocks with. You can
use them in your own menu:

```java
buttons.put(11, new ConfirmMenu.ConfirmButton(true, confirmed -> {
    Bank.withdraw(player, 1000);
    return true;
}, new BankMenu()));

buttons.put(15, new ConfirmMenu.ConfirmButton(false, confirmed -> true, new BankMenu()));
```

The first argument picks confirm (`true`) or cancel (`false`). Both reopen the menu you pass
(or close the inventory if it's `null`). The predicate only runs for the confirm button.
