---
description: A full hotbar of items, given to a player in one call.
icon: grip
---

# ItemLayout

An `ItemLayout` is a full hotbar made of [items](item.md). When you apply it to a player, Kiban:

1. closes their open inventory,
2. sets their game mode,
3. selects the main slot,
4. puts each valid item in its slot.

## Making a layout

| Part | What it does |
| --- | --- |
| `super(mainSlot, gameMode)` | The hotbar slot to select (0–8) and the game mode to set |
| `getItems()` | A map of inventory slot → [`Item`](item.md) |
| `isValid(player)` | Whether this player can get the layout |

Each item's own `isValid` is checked too, so a layout can hold items only some players get.

{% hint style="warning" %}
Clicks only work for items you've registered with `registerItem`. Register every item a layout
uses once in `onEnable`, as well as listing it in the layout.
{% endhint %}

```java
public class LobbyLayout extends ItemLayout {

    public LobbyLayout() {
        super(0, GameMode.ADVENTURE); // hold slot 0, adventure mode
    }

    @Override
    public Map<Integer, Item> getItems() {
        Map<Integer, Item> items = new HashMap<>();

        items.put(0, new ServerSelectorItem());
        items.put(4, new FriendRequestItem());
        items.put(7, new VisibilityToggleItem());
        items.put(8, new StaffToolsItem()); // only staff get it, through its isValid

        return items;
    }

    @Override
    public boolean isValid(Player player) {
        return true;
    }
}
```

## Giving a layout

Give it to a player, for example when they join:

```java
@EventHandler
public void onJoin(PlayerJoinEvent event) {
    Player player = event.getPlayer();

    player.getInventory().clear();
    Kiban.getInstance().getModule(ItemModule.class).setItemLayout(player.getUniqueId(), new LobbyLayout());
}
```

{% hint style="info" %}
`setItemLayout` doesn't clear the inventory first. Clear it yourself if other items might be there.
The layout isn't applied if its `isValid` returns `false`.
{% endhint %}

## Switching layouts

A player has one layout at a time. Applying another replaces it, which makes modes easy:

```java
public class StaffModeLayout extends ItemLayout {

    public StaffModeLayout() {
        super(0, GameMode.CREATIVE);
    }

    @Override
    public Map<Integer, Item> getItems() {
        return Map.of(
                0, new TeleportCompassItem(),
                1, new VanishToggleItem(),
                8, new ExitStaffModeItem()
        );
    }

    @Override
    public boolean isValid(Player player) {
        return player.hasPermission("staff");
    }
}
```

```java
public void toggleStaffMode(Player player) {
    ItemModule items = Kiban.getInstance().getModule(ItemModule.class);
    boolean inStaffMode = items.getItemLayout(player.getUniqueId()) instanceof StaffModeLayout;

    player.getInventory().clear();
    items.setItemLayout(player.getUniqueId(), inStaffMode ? new LobbyLayout() : new StaffModeLayout());
}
```

## Methods

| Method | What it does |
| --- | --- |
| `setItemLayout(uuid, layout)` | Apply a layout and remember it |
| `getItemLayout(uuid)` | The player's current layout, or `null` |
| `removeItemLayout(uuid)` | Forget the player's layout. Their items stay |
| `layout.apply(player)` | Apply a layout without remembering it |
