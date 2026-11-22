---
description: Clickable hotbar items, and layouts that give players a full set of them.
icon: compass
---

# Items

The item module handles **hotbar items**: items like a server selector compass that do something
when right clicked. Group several into an **item layout**, like the lobby hotbar, and give it to a
player in one call.

```java
ItemModule items = Kiban.getInstance().getModule(ItemModule.class);
```

## Items

Extend `Item` and implement three methods:

| Method | What it does |
| --- | --- |
| `createItem(player)` | The item to give. It can be different for each player |
| `onPlayerInteract(event)` | Runs when the player right clicks with it |
| `isValid(player)` | Whether this player should get the item |

```java
public class ServerSelectorItem extends Item {

    @Override
    public ItemStack createItem(Player player) {
        return ItemBuilder.of(Material.COMPASS)
                .name("<aqua>Server Selector <gray>(Right click)")
                .glow()
                .build();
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

Register it once in `onEnable`:

```java
items.registerItem(new ServerSelectorItem());
```

{% hint style="info" %}
Kiban recognises an item by its name and meta, so two items need different names. Items are
stored by class name, so registering the same class twice replaces the first one.
{% endhint %}

### What the module does for you

* **Right click**: runs `onPlayerInteract`.
* **Right clicking a player**: runs `onPlayerInteractEntity` (optional) and cancels the event.
* **Dropping**: blocked, unless the item has the `CAN_DROP` metadata.
* Attributes, enchantment glints and extra tooltips are hidden, and the amount is always 1.

### Per-player items

`createItem` and `isValid` get the player, so an item can change for each one:

```java
public class VisibilityToggleItem extends Item {

    @Override
    public ItemStack createItem(Player player) {
        boolean shown = Settings.isPlayersShown(player);

        return ItemBuilder.of(Material.AIR)
                .dye(shown ? DyeColor.LIME : DyeColor.GRAY)
                .name(shown ? "<green>Players: Shown" : "<gray>Players: Hidden")
                .build();
    }

    @Override
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        Settings.togglePlayersShown(player);
        Kiban.getInstance().getModule(VisibilityModule.class).updateAll(player);
        player.getInventory().setItemInMainHand(this.getItem(player)); // swap in the new look
    }

    @Override
    public boolean isValid(Player player) {
        return true;
    }
}
```

Use `getItem(player)` rather than `createItem` when you hand the item out yourself, so it gets the same flags.

### Staff-only items

```java
@Override
public boolean isValid(Player player) {
    return player.hasPermission("staff.tools");
}
```

### Letting players drop it

```java
@Override
public List<ItemMetadata> getMetadata() {
    return List.of(ItemMetadata.CAN_DROP);
}
```

### Clicking players

```java
public class FriendRequestItem extends Item {

    @Override
    public ItemStack createItem(Player player) {
        return ItemBuilder.of(Material.PLAYER_HEAD).name("<yellow>Add Friend <gray>(Right click a player)").build();
    }

    @Override
    public void onPlayerInteract(PlayerInteractEvent event) {
    }

    @Override
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        Friends.request(event.getPlayer(), (Player) event.getRightClicked());
    }

    @Override
    public boolean isValid(Player player) {
        return true;
    }
}
```

## Layouts

An `ItemLayout` is a full hotbar. When you apply it to a player, Kiban:

1. closes their open inventory,
2. sets their game mode,
3. selects the main slot,
4. puts each valid item in its slot.

Pass the main slot and game mode to the constructor:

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

| Method | What it does |
| --- | --- |
| `setItemLayout(uuid, layout)` | Apply a layout and remember it |
| `getItemLayout(uuid)` | The player's current layout, or `null` |
| `removeItemLayout(uuid)` | Forget the player's layout. Their items stay |
| `getItem(player, itemStack)` | Which registered `Item` an item stack is, or `null` |
