---
description: Clickable hotbar items like a server selector compass.
icon: wand-magic-sparkles
---

# Item

An `Item` is a hotbar item that does something when the player right clicks with it, like a
server selector compass. To give a player several at once, put them in an [ItemLayout](item-layout.md).

```java
ItemModule items = Kiban.getInstance().getModule(ItemModule.class);
```

## Making an item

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

## Per-player items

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

## Staff-only items

```java
@Override
public boolean isValid(Player player) {
    return player.hasPermission("staff.tools");
}
```

## Letting players drop it

```java
@Override
public List<ItemMetadata> getMetadata() {
    return List.of(ItemMetadata.CAN_DROP);
}
```

## Clicking players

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
