package gg.saki.kiban.util.entity;

import gg.saki.kiban.Kiban;
import lombok.experimental.UtilityClass;
import org.apache.commons.lang.WordUtils;
import org.bukkit.Chunk;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;

@UtilityClass
public class EntityUtil {

    private final Map<EntityType, String> names = new HashMap<>();
    private int count = Integer.MAX_VALUE;

    static {
        register("Arrow",            "ARROW");
        register("Bat",              "BAT");
        register("Blaze",            "BLAZE");
        register("Boat",             "BOAT", "OAK_BOAT");
        register("Cave Spider",      "CAVE_SPIDER");
        register("Chicken",          "CHICKEN");
        register("Cow",              "COW");
        register("Creeper",          "CREEPER");
        register("Item",             "DROPPED_ITEM", "ITEM");
        register("Egg",              "EGG");
        register("Ender Crystal",    "ENDER_CRYSTAL", "END_CRYSTAL");
        register("Ender Dragon",     "ENDER_DRAGON");
        register("Ender Pearl",      "ENDER_PEARL");
        register("Ender Signal",     "ENDER_SIGNAL", "EYE_OF_ENDER");
        register("Enderman",         "ENDERMAN");
        register("Experience Orb",   "EXPERIENCE_ORB");
        register("Falling Block",    "FALLING_BLOCK");
        register("Fireball",         "FIREBALL");
        register("Firework",         "FIREWORK", "FIREWORK_ROCKET");
        register("Fishing Rod Hook", "FISHING_HOOK", "FISHING_BOBBER");
        register("Ghast",            "GHAST");
        register("Giant",            "GIANT");
        register("Horse",            "HORSE");
        register("Iron Golem",       "IRON_GOLEM");
        register("Item Frame",       "ITEM_FRAME");
        register("Lead Hitch",       "LEASH_HITCH", "LEASH_KNOT");
        register("Lightning",        "LIGHTNING", "LIGHTNING_BOLT");
        register("Magma Cube",       "MAGMA_CUBE");
        register("Minecart",         "MINECART");
        register("Chest Minecart",   "MINECART_CHEST", "CHEST_MINECART");
        register("Furnace Minecart", "MINECART_FURNACE", "FURNACE_MINECART");
        register("Hopper Minecart",  "MINECART_HOPPER", "HOPPER_MINECART");
        register("Spawner Minecart", "MINECART_MOB_SPAWNER", "SPAWNER_MINECART");
        register("TNT Minecart",     "MINECART_TNT", "TNT_MINECART");
        register("Ocelot",           "OCELOT");
        register("Painting",         "PAINTING");
        register("Pig",              "PIG");
        register("Zombie Pigman",    "PIG_ZOMBIE", "ZOMBIFIED_PIGLIN");
        register("Player",           "PLAYER");
        register("TNT",              "PRIMED_TNT", "TNT");
        register("Sheep",            "SHEEP");
        register("Silverfish",       "SILVERFISH");
        register("Skeleton",         "SKELETON");
        register("Slime",            "SLIME");
        register("Fireball",         "SMALL_FIREBALL");
        register("Snowball",         "SNOWBALL");
        register("Snowman",          "SNOWMAN", "SNOW_GOLEM");
        register("Spider",           "SPIDER");
        register("Potion",           "SPLASH_POTION", "POTION");
        register("Squid",            "SQUID");
        register("Experience Bottle","THROWN_EXP_BOTTLE", "EXPERIENCE_BOTTLE");
        register("Custom",           "UNKNOWN");
        register("Villager",         "VILLAGER");
        register("Witch",            "WITCH");
        register("Wither",           "WITHER");
        register("Wither Skull",     "WITHER_SKULL");
        register("Wolf",             "WOLF");
        register("Zombie",           "ZOMBIE");
    }

    private void register(String displayName, String... entityTypeNames) {
        for (String name : entityTypeNames) {
            try {
                EntityType type = EntityType.valueOf(name);
                names.put(type, displayName);
                return;
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    public String getName(EntityType type) {
        return names.computeIfAbsent(type, k -> WordUtils.capitalizeFully(k.name().toLowerCase().replace(" ", "")));
    }

    public EntityType getByName(String input) {
        for (Map.Entry<EntityType, String> entry : names.entrySet()) {
            if (entry.getValue().replace(" ", "").equalsIgnoreCase(input)) {
                return entry.getKey();
            }
        }
        for (EntityType type : EntityType.values()) {
            if (type.name().equalsIgnoreCase(input)) {
                return type;
            }
        }
        return null;
    }

    public int getEntityCount() {
        return count;
    }

    public int getNewEntityId() {
        return count--;
    }

    public boolean isActive(Entity entity) {
        return Kiban.getAI().getNmsAI().isActive(entity);
    }

    public boolean isMobSpawner(Entity entity) {
        return Kiban.getAI().getNmsAI().isMobSpawner(entity);
    }

    public void setMobSpawner(Entity entity, boolean spawner) {
        Kiban.getAI().getNmsAI().setMobSpawner(entity, spawner);
    }

    public int getEntityCountByChunk(Chunk chunk) {
        int livingCount = 0;
        for (Entity entity : chunk.getEntities()) {
            if (entity instanceof LivingEntity) {
                livingCount++;
            }
        }
        return livingCount;
    }

}
