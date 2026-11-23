---
description: Decide which players can see each other, for vanish, lobbies and spectators.
icon: eye-slash
---

# Visibility

The visibility module decides which players can see which. Use it for vanish, a "hide players"
toggle in the lobby, or keeping players in different games apart.

```java
VisibilityModule visibility = Kiban.getInstance().getModule(VisibilityModule.class);
```

## Adapters

A `VisibilityAdapter` answers one question: *can `player` see `target`?*

```java
public class VanishVisibilityAdapter implements VisibilityAdapter {

    @Override
    public boolean isAbleToSee(Player player, Player target) {
        if (Vanish.isVanished(target)) {
            return player.hasPermission("staff.seevanished");
        }

        return true;
    }
}
```

```java
visibility.addAdapter(new VanishVisibilityAdapter());
```

## Updating

Kiban checks visibility when a player joins. When something changes later, like a player
vanishing, call `updateAll`:

```java
public void setVanished(Player player, boolean vanished) {
    Vanish.set(player, vanished);
    Kiban.getInstance().getModule(VisibilityModule.class).updateAll(player);
}
```

| Method | What it does |
| --- | --- |
| `updateAll(player)` | Re-check `player` against every online player, both ways |
| `update(player, target)` | Re-check one pair, both ways |

## Several rules

{% hint style="warning" %}
With more than one adapter, each one is applied in the order you added it, and **the last one
wins**. To combine rules, put them in one adapter.
{% endhint %}

```java
public class LobbyVisibilityAdapter implements VisibilityAdapter {

    @Override
    public boolean isAbleToSee(Player player, Player target) {
        // vanished staff are hidden from regular players
        if (Vanish.isVanished(target) && !player.hasPermission("staff.seevanished")) {
            return false;
        }

        // players in different games can't see each other
        if (!Objects.equals(Games.get(player), Games.get(target))) {
            return false;
        }

        // the "hide players" setting hides everyone except staff
        if (!Settings.isPlayersShown(player) && !target.hasPermission("staff")) {
            return false;
        }

        return true;
    }
}
```

Pair this with the [visibility toggle item](items/item.md#per-player-items) for a lobby "hide players" button.
