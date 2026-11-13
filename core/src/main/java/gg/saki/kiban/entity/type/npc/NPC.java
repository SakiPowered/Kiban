package gg.saki.kiban.entity.type.npc;

import com.google.gson.annotations.JsonAdapter;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.entity.Entity;
import gg.saki.kiban.entity.type.hologram.Hologram;
import gg.saki.kiban.util.bukkit.GameProfiles;
import gg.saki.kiban.util.bukkit.NMSUtil;
import gg.saki.kiban.util.bukkit.SkinFetcher;
import gg.saki.kiban.util.entity.EntityUtil;
import gg.saki.kiban.util.gson.adapter.NamedTextColorAdapter;
import gg.saki.kiban.util.item.ItemPart;
import gg.saki.kiban.menu.button.Button;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import lombok.Data;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.concurrent.CompletableFuture;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @author ROH0N
 */
@Data
public class NPC extends Entity {

    public static final double FACE_DISTANCE = 7.0;
    public static final double TRACKING_DISTANCE = 32.0;
    public static final String SCOREBOARD_TEAM = "NPC_REGISTRY";

    public static final double HOLOGRAM_OFFSET = 2.2;

    private boolean swing = false;
    private boolean faces = false;

    private boolean hitEffects = false;

    private List<String> commands = new ArrayList<>();
    private Hologram hologram;
    private ItemStack[] equipment = new ItemStack[5];

    private String texture = null;
    private String signature = null;
    private String skinUsername = null;

    private boolean immovable = true;
    private NPCPose pose = NPCPose.STANDING;
    private NPCMainHand mainHand = NPCMainHand.RIGHT;
    private Set<NPCModelPart> hiddenModelParts = new HashSet<>();
    private String description = null;
    private boolean hideDescription = true;

    private boolean glowing = false;
    @JsonAdapter(NamedTextColorAdapter.class)
    private NamedTextColor glowColor = NamedTextColor.WHITE;

    private transient Map<UUID, Optional<NamedTextColor>> glowOverrides = new ConcurrentHashMap<>();

    private boolean mannequinDefaultsBackfilled = false;

    private transient int batId = EntityUtil.getNewEntityId();
    private transient GameProfile profile;
    private final transient Set<UUID> lookingTowards = ConcurrentHashMap.newKeySet();
    private final transient Set<UUID> followingTowards = ConcurrentHashMap.newKeySet();

    public NPC(
            UUID uuid,
            String name,
            Location location
    ) {
        super(uuid, name, location, null);

        this.hologram = new Hologram(UUID.randomUUID(), "NPC_" + this.name + "_HOLOGRAM", location.clone().add(0.0, HOLOGRAM_OFFSET, 0.0), this.getId());
        this.profile = GameProfiles.create(this.uuid, this.name);

        this.init();
    }

    @Override
    public void init() {
        if (this.name.length() > 16) {
            this.name = this.name.substring(0, 15);
        }

        if (this.pose == null) {
            this.pose = NPCPose.STANDING;
        }

        if (this.mainHand == null) {
            this.mainHand = NPCMainHand.RIGHT;
        }

        if (this.hiddenModelParts == null) {
            this.hiddenModelParts = new HashSet<>();
        }

        if (this.glowColor == null) {
            this.glowColor = NamedTextColor.WHITE;
        }

        if (this.glowOverrides == null) {
            this.glowOverrides = new ConcurrentHashMap<>();
        }

        if (!this.mannequinDefaultsBackfilled) {
            this.mannequinDefaultsBackfilled = true;
            this.immovable = true;
            this.hideDescription = true;
            this.flagForSave();
        }

        if (this.profile == null) {
            this.profile = GameProfiles.create(this.uuid, this.name);
        }

        this.applyTextureToProfile();

        if (this.hologram != null) {
            if (this.hologram.getViewers() == null) {
                this.hologram.setViewers(new CopyOnWriteArrayList<>());
            }

            if (this.hologram.getDistanceCache() == null) {
                this.hologram.setDistanceCache(new ConcurrentHashMap<>());
            }

            if (this.hologram.getSelfHandledViewers() == null) {
                this.hologram.setSelfHandledViewers(new ArrayList<>());
            }

            this.hologram.init();
            this.hologram.setLocation(this.location.clone().add(0.0, HOLOGRAM_OFFSET, 0.0));
        }
    }

    public void setFaces(boolean value) {

        if (this.faces == value) {
            return;
        }

        if (!value) {
            this.sendToAll(player -> {
                Kiban.getAI().getEntityAI().rotateNPC(player, this, this.location.getYaw(), this.location.getPitch(), false);
                Kiban.getAI().getEntityAI().swingNPC(player, this);
            });

            this.lookingTowards.clear();
        }

        this.faces = value;
        this.flagForSave();
    }

    @Override
    public void sendCreatePacket(Player player) {
        Kiban.getAI().getEntityAI().sendNPCCreatePacket(player, this);
        Kiban.getAI().getEntityAI().hideNameTag(player, this);

        this.hologram.sendCreatePacket(player);
    }

    @Override
    public void sendUpdatePacket(Player player) {
        Kiban.getAI().getEntityAI().sendNPCUpdatePacket(player, this);
    }

    @Override
    public void sendDestroyPacket(Player player) {
        Kiban.getAI().getEntityAI().sendNPCDestroyPacket(player, this);
        this.hologram.sendDestroyPacket(player);
    }

    @Override
    public void onTick() {
        if (this.hologram != null) {
            this.hologram.onTick();
        }
    }

    @Override
    public void onRemove() {
        if (this.hologram != null) {
            this.hologram.despawn();
        }

        Kiban.getAI().getEntityAI().removeNPCEntity(this);
    }

    @Override
    public void updateLocation(Location location) {
        super.updateLocation(location);
        this.hologram.updateLocation(location.clone().add(
                0.0,
                HOLOGRAM_OFFSET,
                0.0
        ));
    }

    public void setSkin(Player player) {

        Property property = GameProfiles.properties(NMSUtil.getGameProfile(player)).get("textures").stream().findFirst().orElse(null);
        if (property == null) {
            this.setSkinByUsername(player.getName());
            return;
        }

        this.texture = GameProfiles.value(property);
        this.signature = GameProfiles.signature(property);
        this.skinUsername = player.getName();

        this.applyTextureToProfile();

        Kiban.getAI().getEntityAI().sendNPCAppearanceUpdate(this);

        this.flagForSave();
    }

    public void setSkin(Player player, Player target) {

        Property property = GameProfiles.properties(NMSUtil.getGameProfile(player)).get("textures").stream().findFirst().orElse(null);
        if (property == null) {
            return;
        }

        this.texture = GameProfiles.value(property);
        this.signature = GameProfiles.signature(property);
        this.skinUsername = player.getName();

        this.applyTextureToProfile();

        Kiban.getAI().getEntityAI().sendNPCRefreshPacket(target, this);
    }

    public void setSkin(GameProfile profile) {

        Property property = GameProfiles.properties(profile).get("textures").stream().findFirst().orElse(null);
        if (property == null) {
            return;
        }

        this.texture = GameProfiles.value(property);
        this.signature = GameProfiles.signature(property);
        this.skinUsername = GameProfiles.name(profile);

        this.applyTextureToProfile();

        Kiban.getAI().getEntityAI().sendNPCAppearanceUpdate(this);

        this.flagForSave();
    }

    public void setSkin(String username, String texture, String signature) {

        this.texture = texture;
        this.signature = signature;
        this.skinUsername = username;

        this.applyTextureToProfile();

        Kiban.getAI().getEntityAI().sendNPCAppearanceUpdate(this);

        this.flagForSave();
    }

    private void applyTextureToProfile() {

        UUID profileId = GameProfiles.id(this.profile);
        String profileName = GameProfiles.name(this.profile);

        GameProfile updated = GameProfiles.create(
                profileId != null ? profileId : this.uuid,
                profileName != null ? profileName : this.name
        );

        GameProfiles.properties(updated).put(
                "textures",
                new Property("textures",
                        this.texture != null ? this.texture : "",
                        this.signature != null ? this.signature : "")
        );

        this.profile = updated;
    }

    public void setSkin(Player target, String username, String texture, String signature) {

        this.texture = texture;
        this.signature = signature;
        this.skinUsername = username;

        this.applyTextureToProfile();

        Kiban.getAI().getEntityAI().sendNPCRefreshPacket(target, this);
    }

    public void refreshAppearance() {
        Set<UUID> snapshot = new HashSet<>(this.getViewers());
        for (UUID uuid : snapshot) {
            Player viewer = Bukkit.getServer().getPlayer(uuid);
            if (viewer == null || !viewer.isOnline()) {
                continue;
            }

            this.sendDestroyPacket(viewer);
        }
        Bukkit.getServer().getScheduler().runTaskLater(Kiban.getInstance(), () -> {
            for (UUID uuid : snapshot) {
                Player viewer = Bukkit.getServer().getPlayer(uuid);
                if (viewer == null || !viewer.isOnline()) {
                    continue;
                }

                this.sendCreatePacket(viewer);
            }
        }, 4L);
    }

    public void refreshAppearanceFor(Player target) {
        if (target == null || !target.isOnline()) {
            return;
        }

        this.sendDestroyPacket(target);
        Bukkit.getServer().getScheduler().runTaskLater(Kiban.getInstance(), () -> {
            if (target.isOnline()) {
                this.sendCreatePacket(target);
            }
        }, 4L);
    }


    public CompletableFuture<Boolean> setSkinByUsername(String username) {
        return SkinFetcher.fetchAsync(username).thenApplyAsync(skin -> {
            if (skin == null) {
                return Boolean.FALSE;
            }

            Bukkit.getServer().getScheduler().runTask(Kiban.getInstance(), () ->
                    this.setSkin(skin.username, skin.value, skin.signature));
            return Boolean.TRUE;
        });
    }

    public ItemStack getEquipment(int slot) {
        return this.equipment[slot];
    }

    public ItemStack getEquipment(ItemPart part) {
        return this.getEquipment(part.ordinal());
    }

    public void setEquipment(int slot, ItemStack item) {

        if (this.equipment[slot] != null && this.equipment[slot].equals(item)) {
            return;
        }

        this.equipment[slot] = item;

        Kiban.getAI().getEntityAI().sendNPCAppearanceUpdate(this);

        this.flagForSave();
    }

    public void setEquipment(ItemPart part, ItemStack item) {
        this.setEquipment(part.ordinal(), item);
    }

    public void setEquipmentInternal(int slot, ItemStack item) {

        if (this.equipment[slot] != null && this.equipment[slot].equals(item)) {
            return;
        }

        this.equipment[slot] = item;
        this.flagForSave();
    }

    public void setEquipmentInternal(ItemPart part, ItemStack item) {
        this.setEquipmentInternal(part.ordinal(), item);
    }

    @Deprecated
    public void sendEquipment(Player player) {
        Kiban.getAI().getEntityAI().sendNPCRefreshPacket(player, this);
    }

    public void lookTowardsPlayer(Player player, boolean headOnly) {

        Location to = player.getLocation().clone();
        Location fromLocation = this.location.clone();

        double xDiff = to.getX() - fromLocation.getX();
        double yDiff = to.getY() - fromLocation.getY();
        double zDiff = to.getZ() - fromLocation.getZ();

        double distanceXZ = Math.sqrt(xDiff * xDiff + zDiff * zDiff);
        double distanceY = Math.sqrt(distanceXZ * distanceXZ + yDiff * yDiff);

        double yaw = Math.toDegrees(Math.acos(xDiff / distanceXZ));
        double pitch = Math.toDegrees(Math.acos(yDiff / distanceY)) - 90;

        if (zDiff < 0.0) {
            yaw += Math.abs(180 - yaw) * 2;
        }

        yaw -= 90;

        Kiban.getAI().getEntityAI().rotateNPC(player, this, (float) yaw, (float) pitch, headOnly);

        if (this.lookingTowards.contains(player.getUniqueId())) {
            return;
        }

        this.lookingTowards.add(player.getUniqueId());
    }

    public void setImmovable(boolean immovable) {

        if (this.immovable == immovable) {
            return;
        }

        this.immovable = immovable;

        Kiban.getAI().getEntityAI().sendNPCAppearanceUpdate(this);

        this.flagForSave();
    }

    public void setPose(NPCPose pose) {

        if (pose == null || this.pose == pose) {
            return;
        }

        this.pose = pose;

        Kiban.getAI().getEntityAI().sendNPCAppearanceUpdate(this);

        this.flagForSave();
    }

    public void setMainHand(NPCMainHand mainHand) {

        if (mainHand == null || this.mainHand == mainHand) {
            return;
        }

        this.mainHand = mainHand;

        Kiban.getAI().getEntityAI().sendNPCAppearanceUpdate(this);

        this.flagForSave();
    }

    public boolean isModelPartShown(NPCModelPart part) {
        return !this.hiddenModelParts.contains(part);
    }

    public void setModelPartShown(NPCModelPart part, boolean shown) {

        boolean changed = shown
                ? this.hiddenModelParts.remove(part)
                : this.hiddenModelParts.add(part);

        if (!changed) {
            return;
        }

        Kiban.getAI().getEntityAI().sendNPCAppearanceUpdate(this);

        this.flagForSave();
    }

    public void setDescription(String description) {

        if (Objects.equals(this.description, description)) {
            return;
        }

        this.description = description;

        Kiban.getAI().getEntityAI().sendNPCAppearanceUpdate(this);

        this.flagForSave();
    }

    public void setHideDescription(boolean hideDescription) {

        if (this.hideDescription == hideDescription) {
            return;
        }

        this.hideDescription = hideDescription;

        Kiban.getAI().getEntityAI().sendNPCAppearanceUpdate(this);

        this.flagForSave();
    }

    public void setHitEffects(boolean hitEffects) {

        if (this.hitEffects == hitEffects) {
            return;
        }

        this.hitEffects = hitEffects;

        this.flagForSave();
    }

    public void setGlowing(boolean glowing) {

        if (this.glowing == glowing) {
            return;
        }

        this.glowing = glowing;

        Kiban.getAI().getEntityAI().sendNPCGlowUpdate(this);

        this.flagForSave();
    }

    public void setGlowColor(NamedTextColor color) {

        this.requireColor(color);

        if (this.glowColor == color) {
            return;
        }

        this.glowColor = color;

        if (this.glowing) {
            Kiban.getAI().getEntityAI().sendNPCGlowUpdate(this);
        }

        this.flagForSave();
    }

    public void setGlow(boolean glowing, NamedTextColor color) {

        this.requireColor(color);

        if (this.glowing == glowing && this.glowColor == color) {
            return;
        }

        this.glowing = glowing;
        this.glowColor = color;

        Kiban.getAI().getEntityAI().sendNPCGlowUpdate(this);

        this.flagForSave();
    }

    public void setGlow(Player viewer, NamedTextColor color) {

        this.requireColor(color);

        if (viewer == null) {
            return;
        }

        this.glowOverrides.put(viewer.getUniqueId(), Optional.of(color));

        Kiban.getAI().getEntityAI().sendNPCGlowUpdate(viewer, this);
    }

    public void hideGlow(Player viewer) {

        if (viewer == null) {
            return;
        }

        this.glowOverrides.put(viewer.getUniqueId(), Optional.empty());

        Kiban.getAI().getEntityAI().sendNPCGlowUpdate(viewer, this);
    }

    public void clearGlow(Player viewer) {

        if (viewer == null || this.glowOverrides.remove(viewer.getUniqueId()) == null) {
            return;
        }

        Kiban.getAI().getEntityAI().sendNPCGlowUpdate(viewer, this);
    }

    public void clearGlows() {

        if (this.glowOverrides.isEmpty()) {
            return;
        }

        this.glowOverrides.clear();

        Kiban.getAI().getEntityAI().sendNPCGlowUpdate(this);
    }

    public NamedTextColor getGlowColor(Player viewer) {

        if (viewer != null) {
            Optional<NamedTextColor> override = this.glowOverrides.get(viewer.getUniqueId());

            if (override != null) {
                return override.orElse(null);
            }
        }

        return this.glowing ? this.glowColor : null;
    }

    public boolean isGlowing(Player viewer) {
        return this.getGlowColor(viewer) != null;
    }

    private void requireColor(NamedTextColor color) {
        if (color == null) {
            throw new IllegalArgumentException("Glow colour must not be null");
        }
    }

    public GameMode getGameMode(Player player) {
        return GameMode.CREATIVE;
    }

    public Map<Integer, Button> getEditorButtons() {
        return new HashMap<>();
    }

}
