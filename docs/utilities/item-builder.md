---
description: Build items in one line, with MiniMessage names and lore.
icon: hammer
---

# ItemBuilder

`ItemBuilder` makes items in one chain. Names and lore are [MiniMessage](https://docs.advntr.dev/minimessage/format.html),
and the italics Minecraft adds to custom names are removed for you.

```java
ItemStack sword = ItemBuilder.of(Material.DIAMOND_SWORD)
        .name("<aqua><b>Frost Blade")
        .lore(
                "<gray>A blade forged in ice.",
                "",
                "<blue>+5 Frost damage"
        )
        .enchant(Enchantment.SHARPNESS, 5)
        .unbreakable(true)
        .flags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_UNBREAKABLE)
        .build();
```

## Starting

| Method | What it does |
| --- | --- |
| `ItemBuilder.of(material)` | Start from a material |
| `ItemBuilder.of(material, amount)` | Start from a material with an amount |
| `ItemBuilder.copyOf(itemStack)` | Start from a copy of an item |
| `ItemBuilder.copyOf(builder)` | Start from a copy of another builder |

## Name and lore

| Method | What it does |
| --- | --- |
| `name(text)` | Set the name |
| `lore(lines...)` | Set the lore. Also takes a `Collection<String>` |
| `addToLore(lines)` | Add lines to the end |
| `setLoreLine(index, text)` | Change one line |
| `loreComponents(components)` | Set the lore from Adventure components |

## Looks

| Method | What it does |
| --- | --- |
| `amount(n)` | Stack size |
| `enchant(enchantment, level)` / `removeEnchant(enchantment)` | Enchantments |
| `glow()` | The enchantment glint, with no enchantments shown |
| `unbreakable(true)` | Unbreakable |
| `flags(flags...)` | Add `ItemFlag`s, like `HIDE_ATTRIBUTES` |
| `color(color)` | Dye leather armor |
| `setFireworkColor(color)` | Color a firework star |

## Colored blocks

These switch the material to the colored version, so start from any material, like `Material.AIR`:

| Method | Makes |
| --- | --- |
| `wool(color)` | Wool |
| `stainedGlassPane(color)` | Stained glass pane |
| `stainedGlass(color)` | Stained glass |
| `carpet(color)` | Carpet |
| `bed(color)` | Bed |
| `terracotta(color)` | Terracotta |
| `concrete(color)` | Concrete |
| `dye(color)` | Dye |

```java
ItemStack confirm = ItemBuilder.of(Material.AIR).wool(DyeColor.LIME).name("<green>Confirm").build();
ItemStack filler = ItemBuilder.of(Material.AIR).stainedGlassPane(DyeColor.BLACK).name(" ").build();
```

## Player heads

```java
ItemStack head = ItemBuilder.of(Material.PLAYER_HEAD)
        .owner(player.getName())
        .name("<yellow>" + player.getName())
        .build();

ItemStack custom = ItemBuilder.of(Material.PLAYER_HEAD)
        .texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvLi4uIn19fQ==") // base64 texture
        .name("<gold>Treasure")
        .build();
```

`owner` and `texture` only work on heads. On other items they throw an error.
