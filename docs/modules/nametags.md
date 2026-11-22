---
description: Per-viewer nametag prefixes and suffixes, with Lunar Client support.
icon: tag
---

# Nametags

The nametag module sets the prefix and suffix above each player's head, and their color in the
tablist. It's **per viewer**: you decide what player A sees above player B, so teammates can show
green and enemies red.

```java
NameTagModule nameTags = Kiban.getInstance().getModule(NameTagModule.class);
```

## Setting the adapter

`getEntry(player, target)` is asked: *what should `player` see above `target`?*

```java
nameTags.setAdapter(new NameTagAdapter() {
    @Override
    public NameTagEntry getEntry(Player player, Player target) {
        if (target.hasPermission("rank.admin")) {
            return new NameTagEntry("admin", "<red>[Admin] ", "");
        }

        if (target.hasPermission("rank.vip")) {
            return new NameTagEntry("vip", "<green>[VIP] ", "");
        }

        return new NameTagEntry("default", "<gray>", "");
    }

    @Override
    public List<String> getLunarEntry(Player player, Player target) {
        return null; // no Lunar Client nametag
    }
});
```

## NameTagEntry

```java
new NameTagEntry(team, prefix, suffix, options...)
```

| Argument | What it is |
| --- | --- |
| `team` | A name for this kind of tag, like `"admin"`. Players with the same team name share a scoreboard team |
| `prefix` | Text before the name. Its first color also colors the name |
| `suffix` | Text after the name |
| `options` | Optional `NameTagOption`s |

{% hint style="info" %}
The tablist sorts players by team name, alphabetically. To show admins first, start their team
name with something that sorts early, like `"a_admin"`, `"b_vip"`, `"z_default"`.
{% endhint %}

### Options

| Option | What it does |
| --- | --- |
| `SHOW_INVISIBILITY` | Keep the nametag visible when the target has the invisibility effect. Without it, invisible players' nametags are hidden |

```java
return new NameTagEntry("staff", "<aqua>[Staff] ", "", NameTagOption.SHOW_INVISIBILITY);
```

## Per-viewer tags

Because you get both players, you can compare them:

```java
@Override
public NameTagEntry getEntry(Player player, Player target) {
    if (player.equals(target)) {
        return new NameTagEntry("self", "<green>", "");
    }

    Team viewerTeam = Teams.get(player);
    Team targetTeam = Teams.get(target);

    if (viewerTeam != null && viewerTeam.equals(targetTeam)) {
        return new NameTagEntry("friendly", "<green>", " <gray>[" + targetTeam.getName() + "]");
    }

    return new NameTagEntry("enemy", "<red>", "");
}
```

## Health below the name

Return `true` from `showHealth` to show hearts under every nametag the player sees:

```java
@Override
public boolean showHealth(Player player) {
    return Matches.isInGame(player); // only during matches
}
```

## Lunar Client

If [Apollo](https://lunarclient.dev/apollo/introduction) is installed, players on Lunar Client get
a multi-line nametag. Return extra lines from `getLunarEntry`, top to bottom. Kiban adds the
normal prefix, name and suffix as the last line for you. Return `null` for the normal nametag:

```java
@Override
public List<String> getLunarEntry(Player player, Player target) {
    return List.of(
            "<gold>" + Clans.getTag(target),
            "<gray>Level " + Levels.get(target)
    );
}
```

This shows as:

```
Saki
Level 42
[Admin] Notch
```

## Updating nametags

Nametags don't update on their own. Tell the module when something changes, like a rank change
or a player joining a team:

| Method | Updates |
| --- | --- |
| `updateAll(player)` | What everyone sees above `player`, **and** what `player` sees above everyone |
| `update(player)` | What everyone sees above `player` |
| `update(player, viewer)` | What `viewer` sees above `player` |

```java
public void setRank(Player player, Rank rank) {
    Ranks.set(player, rank);
    Kiban.getInstance().getModule(NameTagModule.class).updateAll(player);
}
```

Updates are batched and sent 4 times a second, so calling these often is fine.
