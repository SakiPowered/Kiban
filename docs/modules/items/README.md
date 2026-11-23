---
description: Clickable hotbar items, and layouts that give players a full set of them.
icon: compass
---

# Items

The item module handles **hotbar items**: items like a server selector compass that do something
when right clicked.

```java
ItemModule items = Kiban.getInstance().getModule(ItemModule.class);
```

| Type | What it is |
| --- | --- |
| [`Item`](item.md) | One clickable item, like a server selector |
| [`ItemLayout`](item-layout.md) | A full hotbar of items, like the lobby hotbar, given to a player in one call |

<table data-view="cards">
<thead><tr><th></th><th></th><th data-hidden data-card-target data-type="content-ref"></th></tr></thead>
<tbody>
<tr><td><strong>Item</strong></td><td>Make an item, handle right clicks, and decide who gets it.</td><td><a href="item.md">Item</a></td></tr>
<tr><td><strong>ItemLayout</strong></td><td>Put several items in their slots and set the game mode in one call.</td><td><a href="item-layout.md">ItemLayout</a></td></tr>
</tbody>
</table>

## What the module does for you

* **Right click**: runs `onPlayerInteract`.
* **Right clicking a player**: runs `onPlayerInteractEntity` (optional) and cancels the event.
* **Dropping**: blocked, unless the item has the `CAN_DROP` metadata.
* Attributes, enchantment glints and extra tooltips are hidden, and the amount is always 1.

## Module methods

| Method | What it does |
| --- | --- |
| `registerItem(item)` | Register an `Item`. Do this once in `onEnable` |
| `getItem(player, itemStack)` | Which registered `Item` an item stack is, or `null` |
| `setItemLayout(uuid, layout)` | Apply an `ItemLayout` and remember it |
| `getItemLayout(uuid)` | The player's current layout, or `null` |
| `removeItemLayout(uuid)` | Forget the player's layout. Their items stay |
