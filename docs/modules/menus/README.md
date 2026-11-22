---
description: Chest, paginated, box, hopper and confirm menus.
icon: table-cells
---

# Menus

A menu is an inventory screen made of [buttons](buttons.md). Kiban has these kinds:

| Menu | Use it for |
| --- | --- |
| [`Menu`](#menu) | A normal chest menu with buttons in fixed slots |
| [`PaginatedMenu`](#paginatedmenu) | A list too long for one screen, with page arrows |
| [`BoxMenu`](#boxmenu) | A paginated menu inside a black glass frame |
| [`HopperMenu`](#hoppermenu) | A small five-slot menu |
| [`ConfirmMenu`](#confirmmenu) | A yes/no question |
| [`DialogMenu`](dialogs.md) | The native dialog screen with text fields, sliders and toggles (1.21.6+) |
| [`ItemEditorMenu`](item-editor.md) | A menu where staff drag in items to build a layout |

## Menu

Extend `Menu` and implement two methods:

* `getTitle(player)`: the inventory title.
* `getButtons(player)`: a map of slot → button.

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
                return ItemBuilder.of(Material.PLAYER_HEAD)
                        .owner(player.getName())
                        .name("<yellow>" + player.getName())
                        .lore("<gray>Kills: <white>" + Stats.getKills(player))
                        .build();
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

Open it with:

```java
new ProfileMenu().open(player);
```

{% hint style="info" %}
Create a **new menu object** every time you open one. A menu remembers the player it was opened
for, and calling `open` again on the same object only refreshes it.
{% endhint %}

### Slots

Slots count from `0` in the top-left corner, left to right, 9 per row. `getSlot(x, y)` converts a
column and row:

```
 0  1  2  3  4  5  6  7  8
 9 10 11 12 13 14 15 16 17
18 19 20 21 22 23 24 25 26
```

```java
buttons.put(this.getSlot(4, 1), button); // column 4, row 1 = slot 13
```

### Size

By default the menu is as many rows as it needs to fit its highest slot, up to 6 rows. Override
`getSize` to force a size:

```java
@Override
public int getSize(Player player, Map<Integer, Button> buttons) {
    return 9 * 3; // always 3 rows
}
```

{% hint style="warning" %}
Titles longer than 32 characters are cut off, and the limit counts MiniMessage tags too. Keep
titles short.
{% endhint %}

### Methods you can override

| Method | Default | What it does |
| --- | --- | --- |
| `getTitle(player)` | required | The title |
| `getButtons(player)` | required | Slot → button map |
| `getSize(player, buttons)` | fits the buttons | Number of slots (a multiple of 9) |
| `isFill(player, buttons)` | `false` | Fill empty slots with black glass |
| `isFillFiltered(slot)` | `false` | Return `true` to leave that slot empty when filling |
| `isRefresh(player, buttons)` | `false` | Redraw the menu automatically, about once a second |
| `onClose(player)` | nothing | Runs when the player closes the menu |
| `onUpdate()` | nothing | Runs before each automatic refresh |
| `isAllowedToInsertItem(player, slot, item, shift)` | `false` | Let the player place items from their cursor into the menu |
| `isInventoryMechanicAllowed(player)` | `false` | Let the player click items in their own inventory while the menu is open |

### Filling empty slots

```java
@Override
public boolean isFill(Player player, Map<Integer, Button> buttons) {
    return true;
}
```

Every empty slot becomes a black glass pane, which players can't take.

### Auto-refresh

Return `true` from `isRefresh` and the menu redraws itself about once a second while it's open.
That's useful for live data like a countdown or an online player count:

```java
public class ServerStatusMenu extends Menu {

    @Override
    public String getTitle(Player player) {
        return "<dark_gray>Status";
    }

    @Override
    public boolean isRefresh(Player player, Map<Integer, Button> buttons) {
        return true;
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        return Map.of(4, new ItemButton(ItemBuilder.of(Material.CLOCK)
                .name("<yellow>Online: <white>" + Bukkit.getOnlinePlayers().size())
                .build()));
    }
}
```

To refresh less often, set `autoRefreshTick` to a number of ticks above 20 in the constructor:

```java
public ServerStatusMenu() {
    this.autoRefreshTick = 100; // every 5 seconds
}
```

### Redrawing after a click

When a button changes something the menu shows, mark the menu for an update in `onClick` and
return `true` from `isRefresh`:

```java
buttons.put(11, new Button() {
    @Override
    public ItemStack getItem(Player player) {
        return ItemBuilder.of(Material.LEVER).name("<yellow>Notifications: " + (Settings.isOn(player) ? "<green>On" : "<red>Off")).build();
    }

    @Override
    public void onClick(Player player, InventoryClickEvent event) {
        Settings.toggle(player);
        this.queueUpdate(player); // mark the menu as changed
    }

    @Override
    public boolean isRefresh(Player player) {
        return true; // redraw it after this click
    }
});
```

{% hint style="info" %}
You need both. `isRefresh` redraws the menu after the click, and `queueUpdate` tells it that
buttons of the same type have changed. Without `queueUpdate`, a button of the same type in the
same slot keeps its old item.
{% endhint %}

To redraw from outside a click, for example after a database call, run this on the main thread:

```java
menu.queueUpdate();
menu.update(player);
```

### Letting players move items

By default players can't take items out of a menu or put items in. Allow it per button with
[`isAllowedToInteract`](buttons.md#button), or per slot with `isAllowedToInsertItem`:

```java
@Override
public boolean isAllowedToInsertItem(Player player, int slot, ItemStack item, boolean shift) {
    return slot == 13 && item.getType() == Material.DIAMOND; // only diamonds, only in the middle
}
```

## PaginatedMenu

A `PaginatedMenu` splits a long list of buttons over pages. Instead of `getButtons`, implement:

* `getPagedButtons(player)`: every button in the list, numbered from `0`.
* `getButtonsPerPage(player)`: how many fit on one page.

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
            buttons.put(index++, new ItemButton(ItemBuilder.of(Material.PLAYER_HEAD)
                    .owner(online.getName())
                    .name("<yellow>" + online.getName())
                    .build()));
        }

        return buttons;
    }

    @Override
    public int getButtonsPerPage(Player player) {
        return 27;
    }
}
```

The layout:

* The top row holds the controls: previous page in slot `0`, next page in slot `8`, and a back button in slot `4` if you set a back menu.
* The list starts on the second row, at slot `9`.

### Opening on a page

```java
new PlayerListMenu().open(player);    // page 1
new PlayerListMenu().open(player, 3); // page 3
```

### Back button

`withBackMenu` adds a [`BackButton`](buttons.md#backbutton) that reopens another menu:

```java
new PlayerListMenu().withBackMenu(new ProfileMenu()).open(player);
```

### Static buttons

Buttons from `getStaticButtons` show on every page, in fixed slots:

```java
@Override
public Map<Integer, Button> getStaticButtons(Player player) {
    return Map.of(49, new ItemButton(ItemBuilder.of(Material.BARRIER).name("<red>Close").build(), event -> {
        event.getWhoClicked().closeInventory();
        return true;
    }));
}
```

### Custom layout

| Method | Default | What it does |
| --- | --- | --- |
| `getButtonSlots()` | empty (start at slot 9) | The slots the list fills, in order |
| `getPageSlots()` | `(0, 8)` | Slots for the previous and next arrows. Return `null` to hide them |
| `getBackSlot()` | `4` | Slot for the back button |
| `getStaticButtons(player)` | none | Buttons that show on every page |

```java
@Override
public int[] getButtonSlots() {
    return new int[]{20, 21, 22, 23, 24}; // one row of five in the middle
}

@Override
public int getButtonsPerPage(Player player) {
    return this.getButtonSlots().length;
}
```

### Page methods

| Method | What it does |
| --- | --- |
| `getPage()` | The current page, starting at 1 |
| `getPages()` | The number of pages |
| `setPage(page, player)` | Jump to a page and redraw |

## BoxMenu

A `BoxMenu` is a paginated menu with a ready-made layout: five rows, a black glass frame, the list
in the middle 7 × 3, page arrows on the sides (slots `18` and `26`) and the back button at the
bottom (slot `40`). You only need `getTitle` and `getPagedButtons`.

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
            buttons.put(index++, new ItemButton(cosmetic.getIcon(), event -> {
                cosmetic.equip((Player) event.getWhoClicked());
                return true;
            }));
        }

        return buttons;
    }
}
```

21 buttons fit on each page. `BoxMenu.SLOTS` holds the slot numbers of the middle area if you need them.

## HopperMenu

A five-slot hopper inventory. `HopperMenu.FANCY_SLOTS` has centered layouts for 1 to 5 buttons:

```java
public class VoteMenu extends HopperMenu {

    @Override
    public String getTitle(Player player) {
        return "<dark_gray>Vote for a map";
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        List<GameMap> maps = Maps.getVoteOptions(); // 3 maps
        int[] slots = HopperMenu.FANCY_SLOTS[maps.size() - 1]; // {1, 2, 3}

        Map<Integer, Button> buttons = new HashMap<>();

        for (int i = 0; i < maps.size(); i++) {
            GameMap map = maps.get(i);
            buttons.put(slots[i], new ItemButton(map.getIcon(), event -> {
                Votes.vote((Player) event.getWhoClicked(), map);
                return true;
            }));
        }

        return buttons;
    }
}
```

## ConfirmMenu

A five-row menu with a 3 × 3 green **Confirm** block on the left and a 3 × 3 red **Cancel** block
on the right. Pass a title, what to do on confirm, and the menu to go back to afterwards:

```java
new ConfirmMenu("<red>Delete your island?", confirmed -> {
    Islands.delete(player);
    return true;
}, new ProfileMenu()) {}.open(player);
```

* Both buttons reopen the menu you passed.
* The predicate only runs when the player clicks **Confirm**.
* The `{}` is needed because `ConfirmMenu` is abstract.

{% hint style="warning" %}
Always pass a menu to go back to. A `ConfirmMenu` without one throws an error when it opens.
For a confirm screen that just closes, use a [`ConfirmDialog`](dialogs.md#confirmdialog).
{% endhint %}

## Finding a player's open menu

```java
MenuModule menus = Kiban.getInstance().getModule(MenuModule.class);

Menu open = menus.getMenuById(player.getUniqueId()); // null if none is open
```
