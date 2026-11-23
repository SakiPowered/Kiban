---
description: Mannequin NPCs with skins, equipment, poses, glow and particle animations.
icon: user
---

# NPCs

An NPC is a vanilla `Mannequin` entity with a player skin. Kiban spawns it as a real entity, hides it
by default, and shows it to each player who is close enough. It's invulnerable, has no gravity,
can't collide, and isn't saved with the world. Kiban saves it to its own file instead (see
[Saving](README.md#saving)).

```java
EntityModule entities = Kiban.getInstance().getModule(EntityModule.class);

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

## Running commands on click

An NPC's command list runs as the player whenever they right click it. Unlike `onRightClick`,
the list is saved:

```java
npc.getCommands().add("warp pvp");
npc.flagForSave();
```

## Skins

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

## Equipment

```java
npc.setEquipment(ItemPart.HAND, new ItemStack(Material.DIAMOND_SWORD));
npc.setEquipment(ItemPart.HELMET, new ItemStack(Material.GOLDEN_HELMET));
npc.setEquipment(ItemPart.CHESTPLATE, new ItemStack(Material.DIAMOND_CHESTPLATE));
npc.setEquipment(ItemPart.LEGGINGS, new ItemStack(Material.DIAMOND_LEGGINGS));
npc.setEquipment(ItemPart.BOOTS, new ItemStack(Material.DIAMOND_BOOTS));
```

## Appearance and behavior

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

## Lines above the head

Each NPC has its own [hologram](holograms.md) above its head:

```java
npc.getHologram().addText("<gold><b>SHOP");
npc.getHologram().addText("<gray>Right click to browse");
```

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
