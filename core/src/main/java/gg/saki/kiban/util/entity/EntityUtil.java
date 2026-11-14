package gg.saki.kiban.util.entity;

import gg.saki.kiban.Kiban;
import lombok.experimental.UtilityClass;
import org.apache.commons.lang.WordUtils;
import org.bukkit.Chunk;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * @author ROH0N
 */
@UtilityClass
public class EntityUtil {

    private final Map<EntityType, String> names = new HashMap<>();
    private final Map<String, EntityType> typesByName = new HashMap<>();
    private int count = Integer.MAX_VALUE;

    static {
        register("Allay",                  "ALLAY");
        register("Armadillo",              "ARMADILLO");
        register("Axolotl",                "AXOLOTL");
        register("Bat",                    "BAT");
        register("Bee",                    "BEE");
        register("Camel",                  "CAMEL");
        register("Cat",                    "CAT");
        register("Chicken",                "CHICKEN");
        register("Cod",                    "COD");
        register("Copper Golem",           "COPPER_GOLEM");
        register("Cow",                    "COW");
        register("Dolphin",                "DOLPHIN");
        register("Donkey",                 "DONKEY");
        register("Fox",                    "FOX");
        register("Frog",                   "FROG");
        register("Glow Squid",             "GLOW_SQUID");
        register("Goat",                   "GOAT");
        register("Happy Ghast",            "HAPPY_GHAST");
        register("Horse",                  "HORSE");
        register("Iron Golem",             "IRON_GOLEM");
        register("Llama",                  "LLAMA");
        register("Mooshroom",              "MOOSHROOM");
        register("Mule",                   "MULE");
        register("Nautilus",               "NAUTILUS");
        register("Ocelot",                 "OCELOT");
        register("Panda",                  "PANDA");
        register("Parrot",                 "PARROT");
        register("Pig",                    "PIG");
        register("Polar Bear",             "POLAR_BEAR");
        register("Pufferfish",             "PUFFERFISH");
        register("Rabbit",                 "RABBIT");
        register("Salmon",                 "SALMON");
        register("Sheep",                  "SHEEP");
        register("Skeleton Horse",         "SKELETON_HORSE");
        register("Sniffer",                "SNIFFER");
        register("Snow Golem",             "SNOW_GOLEM");
        register("Squid",                  "SQUID");
        register("Strider",                "STRIDER");
        register("Sulfur Cube",            "SULFUR_CUBE");
        register("Tadpole",                "TADPOLE");
        register("Trader Llama",           "TRADER_LLAMA");
        register("Tropical Fish",          "TROPICAL_FISH");
        register("Turtle",                 "TURTLE");
        register("Villager",               "VILLAGER");
        register("Wandering Trader",       "WANDERING_TRADER");
        register("Wolf",                   "WOLF");
        register("Zombie Horse",           "ZOMBIE_HORSE");

        register("Blaze",                  "BLAZE");
        register("Bogged",                 "BOGGED");
        register("Breeze",                 "BREEZE");
        register("Camel Husk",             "CAMEL_HUSK");
        register("Cave Spider",            "CAVE_SPIDER");
        register("Creaking",               "CREAKING");
        register("Creeper",                "CREEPER");
        register("Drowned",                "DROWNED");
        register("Elder Guardian",         "ELDER_GUARDIAN");
        register("Ender Dragon",           "ENDER_DRAGON");
        register("Enderman",               "ENDERMAN");
        register("Endermite",              "ENDERMITE");
        register("Evoker",                 "EVOKER");
        register("Ghast",                  "GHAST");
        register("Giant",                  "GIANT");
        register("Guardian",               "GUARDIAN");
        register("Hoglin",                 "HOGLIN");
        register("Husk",                   "HUSK");
        register("Illusioner",             "ILLUSIONER");
        register("Magma Cube",             "MAGMA_CUBE");
        register("Parched",                "PARCHED");
        register("Phantom",                "PHANTOM");
        register("Piglin",                 "PIGLIN");
        register("Piglin Brute",           "PIGLIN_BRUTE");
        register("Pillager",               "PILLAGER");
        register("Ravager",                "RAVAGER");
        register("Shulker",                "SHULKER");
        register("Silverfish",             "SILVERFISH");
        register("Skeleton",               "SKELETON");
        register("Slime",                  "SLIME");
        register("Spider",                 "SPIDER");
        register("Stray",                  "STRAY");
        register("Vex",                    "VEX");
        register("Vindicator",             "VINDICATOR");
        register("Warden",                 "WARDEN");
        register("Witch",                  "WITCH");
        register("Wither",                 "WITHER");
        register("Wither Skeleton",        "WITHER_SKELETON");
        register("Zoglin",                 "ZOGLIN");
        register("Zombie",                 "ZOMBIE");
        register("Zombie Nautilus",        "ZOMBIE_NAUTILUS");
        register("Zombie Villager",        "ZOMBIE_VILLAGER");
        register("Zombified Piglin",       "ZOMBIFIED_PIGLIN");

        register("Arrow",                  "ARROW");
        register("Breeze Wind Charge",     "BREEZE_WIND_CHARGE");
        register("Dragon Fireball",        "DRAGON_FIREBALL");
        register("Egg",                    "EGG");
        register("Ender Pearl",            "ENDER_PEARL");
        register("Evoker Fangs",           "EVOKER_FANGS");
        register("Experience Bottle",      "EXPERIENCE_BOTTLE");
        register("Eye of Ender",           "EYE_OF_ENDER");
        register("Fireball",               "FIREBALL");
        register("Firework",               "FIREWORK_ROCKET");
        register("Fishing Bobber",         "FISHING_BOBBER");
        register("Lingering Potion",       "LINGERING_POTION");
        register("Llama Spit",             "LLAMA_SPIT");
        register("Shulker Bullet",         "SHULKER_BULLET");
        register("Small Fireball",         "SMALL_FIREBALL");
        register("Snowball",               "SNOWBALL");
        register("Spectral Arrow",         "SPECTRAL_ARROW");
        register("Splash Potion",          "SPLASH_POTION");
        register("Trident",                "TRIDENT");
        register("Wind Charge",            "WIND_CHARGE");
        register("Wither Skull",           "WITHER_SKULL");

        register("Acacia Boat",            "ACACIA_BOAT");
        register("Acacia Chest Boat",      "ACACIA_CHEST_BOAT");
        register("Bamboo Raft",            "BAMBOO_RAFT");
        register("Bamboo Chest Raft",      "BAMBOO_CHEST_RAFT");
        register("Birch Boat",             "BIRCH_BOAT");
        register("Birch Chest Boat",       "BIRCH_CHEST_BOAT");
        register("Cherry Boat",            "CHERRY_BOAT");
        register("Cherry Chest Boat",      "CHERRY_CHEST_BOAT");
        register("Dark Oak Boat",          "DARK_OAK_BOAT");
        register("Dark Oak Chest Boat",    "DARK_OAK_CHEST_BOAT");
        register("Jungle Boat",            "JUNGLE_BOAT");
        register("Jungle Chest Boat",      "JUNGLE_CHEST_BOAT");
        register("Mangrove Boat",          "MANGROVE_BOAT");
        register("Mangrove Chest Boat",    "MANGROVE_CHEST_BOAT");
        register("Oak Boat",               "OAK_BOAT");
        register("Oak Chest Boat",         "OAK_CHEST_BOAT");
        register("Pale Oak Boat",          "PALE_OAK_BOAT");
        register("Pale Oak Chest Boat",    "PALE_OAK_CHEST_BOAT");
        register("Spruce Boat",            "SPRUCE_BOAT");
        register("Spruce Chest Boat",      "SPRUCE_CHEST_BOAT");
        register("Minecart",               "MINECART");
        register("Chest Minecart",         "CHEST_MINECART");
        register("Command Block Minecart", "COMMAND_BLOCK_MINECART");
        register("Furnace Minecart",       "FURNACE_MINECART");
        register("Hopper Minecart",        "HOPPER_MINECART");
        register("Spawner Minecart",       "SPAWNER_MINECART");
        register("TNT Minecart",           "TNT_MINECART");

        register("Area Effect Cloud",      "AREA_EFFECT_CLOUD");
        register("Armor Stand",            "ARMOR_STAND");
        register("Block Display",          "BLOCK_DISPLAY");
        register("End Crystal",            "END_CRYSTAL");
        register("Experience Orb",         "EXPERIENCE_ORB");
        register("Falling Block",          "FALLING_BLOCK");
        register("Glow Item Frame",        "GLOW_ITEM_FRAME");
        register("Interaction",            "INTERACTION");
        register("Item",                   "ITEM");
        register("Item Display",           "ITEM_DISPLAY");
        register("Item Frame",             "ITEM_FRAME");
        register("Lead Knot",              "LEASH_KNOT");
        register("Lightning",              "LIGHTNING_BOLT");
        register("Mannequin",              "MANNEQUIN");
        register("Marker",                 "MARKER");
        register("Ominous Item Spawner",   "OMINOUS_ITEM_SPAWNER");
        register("Painting",               "PAINTING");
        register("Player",                 "PLAYER");
        register("Text Display",           "TEXT_DISPLAY");
        register("TNT",                    "TNT");
    }

    private void register(String displayName, String id) {
        EntityType type = byKey(id);

        if (type == null) {
            return;
        }

        names.put(type, displayName);
        typesByName.put(compact(displayName), type);
        typesByName.put(compact(id), type);
    }

    public String getName(EntityType type) {
        return names.computeIfAbsent(type, key -> WordUtils.capitalizeFully(key.name().toLowerCase(Locale.ROOT).replace('_', ' ')));
    }

    public EntityType getByName(String input) {
        EntityType type = typesByName.get(compact(input));
        return type != null ? type : byKey(input);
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

    private EntityType byKey(String id) {
        NamespacedKey key = NamespacedKey.fromString(id.trim().toLowerCase(Locale.ROOT).replace(' ', '_'));

        return key == null ? null : Registry.ENTITY_TYPE.get(key);
    }

    private String compact(String name) {
        return name.toLowerCase(Locale.ROOT).replace(" ", "").replace("_", "");
    }
}
