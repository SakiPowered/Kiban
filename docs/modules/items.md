# Items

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
