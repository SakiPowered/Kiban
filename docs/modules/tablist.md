---
description: A fully custom 4 × 20 tablist with skins, ping bars, header and footer.
icon: table-list
---

# Tablist

The tab module replaces the player list with a grid you control: 4 columns and 20 rows, 80 slots
in total. Each slot has its own text, skin icon and ping bars.

```java
TabModule tab = Kiban.getInstance().getModule(TabModule.class);
```

## The grid

Slots are addressed by column (`x`, 0–3) and row (`y`, 0–19):

```
      x=0        x=1        x=2        x=3
y=0   (0, 0)     (1, 0)     (2, 0)     (3, 0)
y=1   (0, 1)     (1, 1)     (2, 1)     (3, 1)
...
y=19  (0, 19)    (1, 19)    (2, 19)    (3, 19)
```

Slots you don't fill show as blank.

## Setting the adapter

`getSlots` returns a Guava `Table` of column → row → slot:

```java
tab.setAdapter(new TabAdapter() {
    @Override
    public Table<Integer, Integer, TabSlot> getSlots(Player player) {
        Table<Integer, Integer, TabSlot> slots = HashBasedTable.create();

        slots.put(1, 0, new TabSlot("<gold><b>SAKI").skin(TabSkins.YELLOW));
        slots.put(2, 0, new TabSlot("<gray>saki.gg").skin(TabSkins.YELLOW));

        slots.put(0, 2, new TabSlot("<yellow><b>You"));
        slots.put(0, 3, new TabSlot(player.getName()).skin(player).ping(player.getPing()));

        return slots;
    }

    @Override
    public List<String> getHeader(Player player) {
        return List.of("", "<gold><b>Saki Network", "");
    }

    @Override
    public List<String> getFooter(Player player) {
        return List.of("", "<gray>Online: <white>" + Bukkit.getOnlinePlayers().size(), "");
    }
});
```

| Method | Default | What it does |
| --- | --- | --- |
| `getSlots(player)` | required | The grid |
| `getHeader(player)` | none | Lines above the list |
| `getFooter(player)` | none | Lines below the list |
| `isSkinsSupported(player)` | `true` | Show skin icons next to slots |
| `getFiller(player)` | a blank slot | What empty slots show |

The tablist updates 4 times a second.

{% hint style="danger" %}
The adapter is called from Kiban's tab thread, not the main thread. Only read values here.
{% endhint %}

## Slots

A `TabSlot` has text, a skin and a ping. Its methods return the slot, so you can chain them:

```java
new TabSlot("<green>Notch")
        .skin(TabSkins.GREEN)
        .ping(TabLatency.FULL_BARS);
```

| Method | What it does |
| --- | --- |
| `new TabSlot(text)` | A slot with text and a dark gray skin |
| `text(text)` | Change the text |
| `skin(TabSkins.X)` | Use a built-in colored skin |
| `skin(player)` | Use an online player's skin |
| `skin(new TabSkins.TabSkin(texture, signature))` | Use any skin |
| `ping(ms)` | Show the ping bars for that latency |
| `ping(TabLatency.X)` | Show a set number of bars |

### Built-in skins

`TabSkins` has plain colored heads, handy for section headers:

`RED`, `BLUE`, `GREEN`, `YELLOW`, `DARK_GRAY`, `UNKNOWN`, `DEFAULT`

### Ping bars

| `TabLatency` | Shows |
| --- | --- |
| `NO_CONNECTION` | A red ✘ |
| `ONE_BAR` | 1 bar |
| `TWO_BARS` | 2 bars |
| `THREE_BARS` | 3 bars |
| `FOUR_BARS` | 4 bars |
| `FULL_BARS` | 5 bars |

## Example: a staff list

Fill a column with every online staff member:

```java
@Override
public Table<Integer, Integer, TabSlot> getSlots(Player player) {
    Table<Integer, Integer, TabSlot> slots = HashBasedTable.create();

    slots.put(3, 0, new TabSlot("<red><b>Staff").skin(TabSkins.RED));

    int row = 1;
    for (Player online : Bukkit.getOnlinePlayers()) {
        if (row > 19) {
            break; // column is full
        }

        if (online.hasPermission("staff")) {
            slots.put(3, row++, new TabSlot("<red>" + online.getName()).skin(online).ping(online.getPing()));
        }
    }

    return slots;
}
```

## Quick setup

For a tablist that's the same for everyone, use the builder:

```java
tab.setAdapter(builder -> {
    builder.setHeader("<gold><b>Saki Network");
    builder.setFooter("<gray>saki.gg");
    builder.set(1, 0, "<gold><b>Welcome!", TabLatency.FULL_BARS.getValue(), TabSkins.YELLOW);
});
```

## Turning it off

```java
tab.setAdapter((TabAdapter) null); // removes the custom tablist from everyone
```

`PlayerTabCreateEvent` fires when a player joins, before their tablist is made. Cancel it to keep
the normal player list for that player:

```java
@EventHandler
public void onTabCreate(PlayerTabCreateEvent event) {
    if (Bedrock.isBedrockPlayer(event.getPlayer())) {
        event.setCancelled(true);
    }
}
```
