---
description: Packet-based NPCs and holograms, with skins, equipment, clickable lines and particle animations.
icon: robot
---

# Entities

Kiban's NPCs and holograms are sent to players as packets. They aren't real server entities, so
they don't tick, can't be pushed or killed, and don't slow the server down.

```java
EntityModule entities = Kiban.getInstance().getModule(EntityModule.class);
```

## Saving

Entities are **saved by default**. Each one is written to `plugins/Kiban/entities/<name>.json` and
comes back when the server restarts.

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

## NPCs

```java
NPC npc = new NPC(UUID.randomUUID(), "Shopkeeper", location) {
    @Override
    public void onRightClick(Player player) {
        new ShopMenu().open(player);
    }

    @Override
    public void onLeftClick(Player player) {
        ChatUtil.send(player, "<gray>Right click me to open the shop.");
    }
};

npc.setPersistent(false);
npc.setSkinByUsername("Notch");
npc.setFaces(true);

entities.register(npc);
```

`register` spawns the NPC for every nearby player. To remove it, call `entities.destroy(npc)`,
which also deletes its saved file.

### Running commands on click

An NPC's command list runs as the player whenever they right click it. Unlike `onRightClick`,
the list is saved:

```java
npc.getCommands().add("warp pvp");
npc.flagForSave();
```

### Skins

| Method | What it does |
| --- | --- |
| `setSkinByUsername(name)` | Fetch a player's skin by username. Returns a `CompletableFuture<Boolean>` that completes with `true` on success |
| `setSkin(player)` | Copy an online player's skin |
| `setSkin(username, texture, signature)` | Use a texture and signature you already have |
| `setSkin(profile)` | Copy the skin from a `GameProfile` |

```java
npc.setSkinByUsername("Notch").thenAccept(success -> {
    if (!success) {
        Bukkit.getLogger().warning("Couldn't load the skin for " + npc.getName());
    }
});
```

### Equipment

```java
npc.setEquipment(ItemPart.HAND, new ItemStack(Material.DIAMOND_SWORD));
npc.setEquipment(ItemPart.HELMET, new ItemStack(Material.GOLDEN_HELMET));
npc.setEquipment(ItemPart.CHESTPLATE, new ItemStack(Material.DIAMOND_CHESTPLATE));
npc.setEquipment(ItemPart.LEGGINGS, new ItemStack(Material.DIAMOND_LEGGINGS));
npc.setEquipment(ItemPart.BOOTS, new ItemStack(Material.DIAMOND_BOOTS));
```

### Appearance and behavior

| Method | What it does |
| --- | --- |
| `setFaces(true)` | Turn the NPC's head towards players within 7 blocks |
| `setPose(pose)` | `STANDING`, `SNEAKING`, `SWIMMING`, `FALL_FLYING` or `SLEEPING` |
| `setMainHand(hand)` | `RIGHT` or `LEFT` |
| `setModelPartShown(part, shown)` | Show or hide a skin layer: `CAPE`, `JACKET`, `LEFT_SLEEVE`, `RIGHT_SLEEVE`, `LEFT_PANTS_LEG`, `RIGHT_PANTS_LEG`, `HAT` |
| `setGlow(true, color)` | Glow in a color for everyone |
| `setGlow(viewer, color)` | Glow in a color for one player only |
| `hideGlow(viewer)` | Turn the glow off for one player |
| `setHitEffects(true)` | Show the red hurt flash when hit |
| `setImmovable(false)` | Let the NPC be pushed |
| `setDescription(text)` / `setHideDescription(false)` | The small line under the name. Hidden by default |
| `lookTowardsPlayer(player, headOnly)` | Turn to face a player once |

```java
NPC guard = new NPC(UUID.randomUUID(), "Guard", location);

guard.setSkinByUsername("jeb_");
guard.setPose(NPCPose.SNEAKING);
guard.setModelPartShown(NPCModelPart.CAPE, false);
guard.setGlow(true, NamedTextColor.RED);
guard.setEquipment(ItemPart.HAND, new ItemStack(Material.IRON_SWORD));

entities.register(guard);
```

### Lines above the head

Each NPC has its own [hologram](#holograms) above its head:

```java
npc.getHologram().addText("<gold><b>SHOP");
npc.getHologram().addText("<gray>Right click to browse");
```

## Holograms

A hologram is a stack of floating lines. A line can be text, an item, or a clickable button.

```java
Hologram hologram = new Hologram(UUID.randomUUID(), "spawn-info", location);

hologram.setPersistent(false);
hologram.addText("<gold><b>Welcome to Saki");
hologram.addText("<gray>There are <white>{online}</white> players online");
hologram.addItem(new ItemStack(Material.NETHER_STAR));
hologram.addButton("<green>[Click to play]", (player, action) -> player.performCommand("play"));

entities.register(hologram);
```

### Editing lines

Lines are numbered from `0` at the top.

| Method | What it does |
| --- | --- |
| `addText(text)` | Add a text line at the bottom |
| `addText(index, text)` | Insert a text line |
| `addItem(item)` | Add a floating item |
| `addButton(text, action)` | Add a clickable text line |
| `setText(index, text)` | Change a line's text |
| `setText(lines...)` | Replace every line at once |
| `setItem(index, item)` | Change a line to an item |
| `remove(index)` | Remove a line |
| `moveLine(index, delta)` | Move a line up (negative) or down (positive) |
| `getLine(index)` / `size()` | Read lines |

```java
hologram.setText(1, "<gray>Event starts in <white>5 minutes");
hologram.moveLine(2, -1);
```

### Clickable lines

`addButton` returns the line, and the action receives the player and whether they left or right
clicked. Players see the line grow when they look at it.

```java
hologram.addButton("<yellow>[Vote]", (player, action) -> {
    if (action == EntityInteractEvent.EntityInteractAction.RIGHT_CLICK) {
        Votes.open(player);
    }
});
```

### Placeholders

Add a `HologramAdapter` to fill in placeholders. It returns a map of placeholder → value for each
viewer, and text lines are updated about once a second.

```java
entities.addAdapter(player -> {
    HashMap<String, Object> placeholders = new HashMap<>();
    placeholders.put("{online}", Bukkit.getOnlinePlayers().size());
    placeholders.put("{player}", player.getName());
    placeholders.put("{kills}", Stats.getKills(player));
    return placeholders;
});
```

Adapters apply to every hologram, so one adapter can hold all your placeholders.

### Display options

| Method | What it does |
| --- | --- |
| `setBillboard(billboard)` | How lines turn to face players: `CENTER` (default, always faces you), `VERTICAL`, `HORIZONTAL` or `FIXED` |
| `setLineGap(gap)` | Extra space between lines, in blocks. Default `0.05` |
| `setViewRange(range)` | How far away it can be seen, as a multiplier. Default `1.0` |

Text lines have more options. Get the line with `getLine(index)` and cast it to `HologramTextLine`:

```java
HologramTextLine line = (HologramTextLine) hologram.getLine(0);

line.setAlignment(TextAlignment.LEFT); // CENTER, LEFT or RIGHT
line.setShadowed(true);
line.setSeeThrough(true);              // visible through blocks
line.setLineWidth(200);                // wrap width in pixels
```

Item lines can change how the item is shown with `setItemTransform`.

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

## Animations

NPCs can play particle animations around them. There's one of each type for every
`NamedTextColor`, saved by name, like `HALO_GOLD` or `WINGS_AQUA`.

| Animation | Looks like |
| --- | --- |
| `RINGS` | Two orbs circling the waist in opposite directions |
| `HELIX` | Four orbs spiralling up and down the body |
| `HALO` | A spinning ring floating above the head |
| `VORTEX` | Three arms spiralling up from the feet, widening like a tornado |
| `PULSE` | A shockwave ring bursting out along the ground |
| `ATOM` | Three electrons on tilted orbits around the body |
| `CROWN` | A band above the head with spikes rising and falling in a wave |
| `AURA` | Sparks flickering at random around the body |
| `WINGS` | A pair of flapping wings on the back |

```java
npc.getAnimations().add(new HaloAnimation(NamedTextColor.GOLD));
npc.getAnimations().add(entities.getAnimationByName("WINGS_AQUA"));
npc.flagForSave();
```

An NPC can play several animations at once.

### Custom animations

Extend `ParticleAnimation` and place particles in `draw`. It runs every tick with a counter you
can use for movement:

* `dust(location)` places a colored dust particle.
* `offset(location, x, y, z)` moves a point relative to the entity.

```java
public class SquareAnimation extends ParticleAnimation {

    public SquareAnimation(NamedTextColor color) {
        super("SQUARE", "Square", color);
    }

    @Override
    public void draw(Entity entity, Location location, int tick) {
        double size = 0.6;
        double t = (tick % 40) / 40.0 * 4;

        int side = (int) t;
        double along = (t - side) * 2 * size - size;

        double x = side == 0 ? along : side == 1 ? size : side == 2 ? -along : -size;
        double z = side == 0 ? -size : side == 1 ? along : side == 2 ? size : -along;

        this.dust(this.offset(location, x, 0.1, z));
    }
}
```

Register it before your entities load, so saved NPCs that use it can find it:

```java
entities.registerAnimation(new SquareAnimation(NamedTextColor.RED));
```

## Custom entity types

To save your own `Entity` subclass, register it with a label so Kiban can load it again:

```java
entities.registerType(ShopNPC.class, "shop_npc");
```
