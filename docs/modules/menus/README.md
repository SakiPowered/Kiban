# Menus

Kiban has four kinds of menu: normal, paginated, box and native [dialogs](dialogs.md). Menus are made of [buttons](buttons.md).

## Normal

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

## Paginated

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

## Box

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

## Opening menus

```java
new ProfileMenu().open(player);
new PlayerListMenu().withBackMenu(new ProfileMenu()).open(player, 1);
new SettingsDialog().open(player);
```
