# Buttons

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
