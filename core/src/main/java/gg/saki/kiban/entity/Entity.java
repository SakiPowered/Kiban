package gg.saki.kiban.entity;

import com.google.gson.annotations.SerializedName;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.entity.animation.EntityAnimation;
import gg.saki.kiban.util.entity.EntityUtil;
import gg.saki.kiban.util.item.ItemBuilder;
import lombok.Data;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import gg.saki.kiban.util.item.ItemType;

@Data
public abstract class Entity {

    @SerializedName(value = "_id")
    public final UUID uuid;
    public String name;
    public Location location;

    public transient Integer parent = null;

    public EntityVisibility visibility = EntityVisibility.VISIBLE;
    public List<EntityAnimation> animations = new ArrayList<>();

    public transient int id = 0;

    public transient int tick = 0;
    public int noDamageTick = 20;
    public boolean persistent = true;
    public transient boolean initialized = false;

    public transient boolean selfHandledViewing = false;
    public transient List<UUID> selfHandledViewers = new ArrayList<>();

    public transient List<UUID> viewers = new CopyOnWriteArrayList<>();

    private transient ItemStack moveItem;

    private transient boolean needsUpdate = false;
    private transient Map<Location, Double> distanceCache = new ConcurrentHashMap<>();

    public Entity(UUID uuid, String name, Location location, Integer parent) {
        this.uuid = uuid;
        this.name = name;
        this.location = location;
        this.parent = parent;

        this.moveItem = ItemBuilder.of(MOVE_ITEM_TYPE)
                .name(MOVE_ITEM_NAME)
                .lore(MOVE_ITEM_LORE_KEY + (this.parent != null ? this.parent : this.getId()))
                .build();
    }

    public Entity(UUID uuid, String name, Location location) {
        this(uuid, name, location, null);
    }

    public abstract void init();

    public int getId() {
        if (this.id == 0) {
            this.id = EntityUtil.getNewEntityId();
        }

        return this.id;
    }

    public void updateLocation(Location location) {
        this.location = location;
        this.distanceCache.clear();
        this.flagForSave();
    }

    public double getDistance(Location location) {
        return this.location.distance(location);
    }

    public double getDistanceSquared(Location location) {

        if (!Objects.equals(location.getWorld(), this.location.getWorld())) {
            return -1.0;
        }

        if (this.distanceCache.containsKey(location)) {
            return this.distanceCache.get(location);
        }

        double distance = this.location.distanceSquared(location);

        if (distance < DISTANCE) {
            this.distanceCache.put(location, distance);
        }

        return distance;
    }

    public void updateVisibility(EntityVisibility visibility) {
        this.visibility = visibility;
        this.visibility.getAction().test(this);
        this.flagForSave();
    }

    public String getSerializedName() {
        return this.name;
    }

    public abstract void sendCreatePacket(Player player);
    public abstract void sendUpdatePacket(Player player);
    public abstract void sendDestroyPacket(Player player);

    public void sendToAll(Consumer<Player> lambda) {
        for (UUID uuid : this.viewers) {
            Player player = Bukkit.getServer().getPlayer(uuid);
            if (player != null && player.isOnline() && !player.isDead()) {
                lambda.accept(player);
            }
        }
    }

    public List<Player> getAllViewers() {
        List<Player> players = new ArrayList<>();

        for (UUID uuid : this.viewers) {
            Player player = Bukkit.getServer().getPlayer(uuid);

            if (player != null && player.isOnline() && !player.isDead()) {
                players.add(player);
            }
        }

        return players;
    }

    public void onTick() {}
    public void onLeftClick(Player player) {}
    public void onRightClick(Player player) {}

    public void onRemove() {}

    public long getInteractCooldown() {
        return 1000L;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Entity && ((Entity) other).getId() == this.getId();
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(this.getId());
    }

    public boolean isUpdateRequired() {
        return this.needsUpdate;
    }

    public void flagForSave() {

        if (this.parent != null) {
            Entity parentEntity = Kiban.getInstance().getModule(EntityModule.class).getEntityById(this.parent);
            if (parentEntity != null) {
                parentEntity.flagForSave();
            }
        }

        this.needsUpdate = true;
    }

    public static final double DISTANCE = 1000.0;

    public static final Material MOVE_ITEM_TYPE =
            ItemType.firstOrThrow("PIG_SPAWN_EGG", "MONSTER_EGG:90").material();
    public static final String MOVE_ITEM_NAME = "<yellow><b>Move Entity";
    public static final String MOVE_ITEM_LORE_KEY = "<dark_gray>#";
    public static final String MOVE_ITEM_NAME_PLAIN = "Move Entity";
    public static final String MOVE_ITEM_LORE_KEY_PLAIN = "#";

    public static final Map<Material, Double> BLOCK_HEIGHTS = new HashMap<>();

    static {
        putHeight(0.5, "STONE_SLAB", "STEP");
        putHeight(0.5, "OAK_SLAB", "WOOD_STEP");
        putHeight(0.5, "SMOOTH_STONE_SLAB");
        putHeight(0.2, "OAK_TRAPDOOR", "TRAP_DOOR");
        putHeight(0.2, "IRON_TRAPDOOR");
        putHeight(0.0625, "WHITE_CARPET", "CARPET");
    }

    private static void putHeight(double height, String... candidates) {
        ItemType.first(candidates).ifPresent(type -> BLOCK_HEIGHTS.put(type.material(), height));
    }

}
