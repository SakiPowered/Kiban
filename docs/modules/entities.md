# Entities

NPCs and holograms are saved by default. Call `setPersistent(false)` on anything you spawn from
code on every startup.

```java
EntityModule entities = Kiban.getInstance().getModule(EntityModule.class);

NPC npc = new NPC(UUID.randomUUID(), "Shopkeeper", location) {
    @Override
    public void onRightClick(Player player) {
        new ShopMenu().open(player);
    }
};

npc.setPersistent(false);
npc.setSkinByUsername("Notch");
npc.setFaces(true);
npc.setGlow(true, NamedTextColor.GOLD);
npc.setEquipment(ItemPart.HAND, new ItemStack(Material.DIAMOND_SWORD));

entities.register(npc);
```

```java
Hologram hologram = new Hologram(UUID.randomUUID(), "spawn-info", location);

hologram.setPersistent(false);
hologram.addText("<gold><b>Welcome to Saki");
hologram.addText("<gray>There are <white>{online}</white> players online");
hologram.addItem(new ItemStack(Material.NETHER_STAR));
hologram.addButton("<green>[Click to play]", (player, action) -> player.performCommand("play"));

entities.register(hologram);

entities.addAdapter(player -> {
    HashMap<String, Object> placeholders = new HashMap<>();
    placeholders.put("{online}", Bukkit.getOnlinePlayers().size());
    return placeholders;
});
```

## Animations

NPCs can play particle animations, one of each type for every `NamedTextColor`. They are saved by name, like `HALO_GOLD`.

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
```

To add your own, extend `ParticleAnimation`, place dust in `draw` and register it with `entities.registerAnimation` before your entities load:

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
