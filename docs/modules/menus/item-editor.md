---
description: A menu where staff drag items in and out to build a layout, like a loot table or a kit.
icon: pen-to-square
---

# Item editor menus

An `ItemEditorMenu` is a menu that staff can edit by moving real items around. Use it for things
like loot tables, kits or shop layouts, where it's easier to drag items in than to type commands.

* The top row is a toolbar. Slot `4` holds a lever that turns **editing** on and off.
* Below it are your items. When editing is off, each slot shows a display item. When it's on,
  the real items show, and staff can drag them in, out and around.
* One menu object can be open for several players at once. Everyone sees the same layout, and
  editing turns off when the last viewer closes it.

## Example: a loot table

Each slot holds a `LootEntry`, which is an item plus a drop chance:

```java
public class LootEntry {
    private ItemStack item;
    private double chance = 50.0;
    // getters and setters
}
```

First, a button that turns an entry into the item shown in the menu:

```java
public class LootEntryButton extends ItemEditorButton<LootEntry> {

    public LootEntryButton(LootEntry entry) {
        super(entry);
    }

    @Override
    public ItemStack getRaw() {
        return this.getType().getItem(); // the real item, shown while editing
    }

    @Override
    public ItemStack getEditorItem() {
        return ItemBuilder.copyOf(this.getType().getItem())
                .lore("<gray>Chance: <yellow>" + this.getType().getChance() + "%")
                .build(); // shown while not editing
    }
}
```

Then the menu:

```java
public class LootTableMenu extends ItemEditorMenu<LootEntry> {

    private final LootTable table;

    public LootTableMenu(LootTable table) {
        super(LootEntryButton::new);
        this.table = table;
    }

    @Override
    public String getTitle() {
        return "<dark_gray>Loot: " + this.table.getName();
    }

    @Override
    public int getSize() {
        return 9 * 3; // three rows of items, under the toolbar
    }

    @Override
    public Map<Integer, LootEntry> getItems() {
        return this.table.getEntries(); // must be a mutable map, Kiban changes it
    }

    @Override
    public LootEntry create(ItemStack item, int slot) {
        LootEntry entry = new LootEntry();
        entry.setItem(item);
        return entry; // return null to reject the item
    }

    @Override
    public void addToItem(LootEntry entry, int amount) {
        entry.getItem().setAmount(entry.getItem().getAmount() + amount);
    }

    @Override
    public void setItemAmount(LootEntry entry, int amount) {
        entry.getItem().setAmount(amount);
    }

    @Override
    public void onItemAdd(int slot, LootEntry entry) {
        this.table.save();
    }

    @Override
    public void onItemRemove(int slot, LootEntry entry) {
        this.table.save();
    }
}
```

Keep one menu per loot table and open it for everyone who wants to edit:

```java
lootTable.getEditor().open(player);
```

## Methods

| Method | Required | What it does |
| --- | --- | --- |
| `getTitle()` | yes | The title |
| `getSize()` | yes | Slots for items, not counting the toolbar row |
| `getItems()` | yes | A mutable map of slot → value. Slot `0` is the first slot under the toolbar |
| `create(item, slot)` | yes | Turn an item that was dropped in into a value. Return `null` to reject it |
| `addToItem(value, amount)` | yes | An item was stacked onto an existing one |
| `setItemAmount(value, amount)` | yes | Set an item's amount |
| `isAllowed(item)` | no | Return `false` to block an item from being placed |
| `onItemAdd(slot, value)` | no | An item was placed |
| `onItemRemove(slot, value)` | no | An item was taken out |
| `onItemSlotChange(slot, value)` | no | An item was moved to another slot |
| `getEditorButtons()` | no | Extra toolbar buttons, slot 0–8. Slot 4 is the edit lever |

For more items than fit on one screen, extend `PaginatedItemEditorMenu` instead. It works the
same way, with page arrows in the toolbar.
