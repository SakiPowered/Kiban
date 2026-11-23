---
description: NPCs and holograms built on vanilla Mannequin, TextDisplay and ItemDisplay entities.
icon: robot
---

# Entities

The entity module manages NPCs and holograms. They're built on vanilla entities:

| Kiban type | Vanilla entities |
| --- | --- |
| [NPC](npcs.md) | `Mannequin` |
| [Hologram](holograms.md) | `TextDisplay` for text lines, `ItemDisplay` for item lines, plus an `Interaction` for clickable lines |

Kiban spawns these as real entities, but:

* they're **hidden by default** and shown to each player who comes within range, so you can show an entity to some players and not others,
* they're invulnerable and have no gravity,
* they **aren't saved with the world**. Kiban saves NPCs and holograms to its own files and spawns them again on startup.

```java
EntityModule entities = Kiban.getInstance().getModule(EntityModule.class);
```

<table data-view="cards">
<thead><tr><th></th><th></th><th data-hidden data-card-target data-type="content-ref"></th></tr></thead>
<tbody>
<tr><td><strong>NPCs</strong></td><td>Skins, equipment, poses, glow, click actions and particle animations.</td><td><a href="npcs.md">NPCs</a></td></tr>
<tr><td><strong>Holograms</strong></td><td>Floating text and items, clickable lines and placeholders.</td><td><a href="holograms.md">Holograms</a></td></tr>
</tbody>
</table>

## Registering and removing

```java
entities.register(npc);  // spawns it for nearby players
entities.destroy(npc);   // removes it and deletes its saved file
```

## Saving

Entities are **saved by default**. Each one is written to `plugins/Kiban/entities/<name>.json` and
comes back when the server restarts.

`setPersistent` only controls Kiban's file. The vanilla `Mannequin` and display entities are never
saved with the world either way.

{% hint style="warning" %}
A saved entity reloads as a plain `NPC` or `Hologram`, so any methods you overrode, like
`onRightClick`, are lost on restart. If you spawn an entity from code every time the server
starts, call `setPersistent(false)` so it isn't saved as well.
{% endhint %}

| You want | Use |
| --- | --- |
| An NPC you place once that runs a command | A saved NPC with `getCommands()` |
| An NPC with custom click code | `setPersistent(false)` and spawn it from code on every startup |
| To react to clicks on any saved NPC | Listen to [`EntityInteractEvent`](#events) |

Names are unique: the module looks entities up by name, and the name is used for the file.

## Visibility

```java
npc.updateVisibility(EntityVisibility.HIDDEN);  // hide from everyone
npc.updateVisibility(EntityVisibility.VISIBLE); // show to everyone (default)
```

`VISIBLE_SELF` only shows the entity to the players in its `getSelfHandledViewers()` list, which
is useful for quest NPCs that only some players should see:

```java
npc.getSelfHandledViewers().add(player.getUniqueId());
npc.updateVisibility(EntityVisibility.VISIBLE_SELF);
```

## Finding entities

```java
Entity byName = entities.getEntityByName("Shopkeeper");
Entity byUuid = entities.getEntityByUuid(uuid);
Set<Entity> all = entities.getAllEntities();
```

## Events

| Event | When | Cancellable |
| --- | --- | --- |
| `EntityInteractEvent` | A player left or right clicks an NPC or hologram | No |
| `HologramLineClickEvent` | A player clicks a hologram line. Has the hologram, line and line index | Yes |

```java
@EventHandler
public void onInteract(EntityInteractEvent event) {
    if (event.getEntity().getName().equals("Shopkeeper")
            && event.getAction() == EntityInteractEvent.EntityInteractAction.RIGHT_CLICK) {
        new ShopMenu().open(event.getPlayer());
    }
}
```

Clicks have a cooldown of 1 second per player. Override `getInteractCooldown()` to change it.

## Custom entity types

To save your own `Entity` subclass, register it with a label so Kiban can load it again:

```java
entities.registerType(ShopNPC.class, "shop_npc");
```
