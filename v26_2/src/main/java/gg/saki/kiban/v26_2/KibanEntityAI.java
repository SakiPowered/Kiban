package gg.saki.kiban.v26_2;

import gg.saki.kiban.entity.EntityModule;
import gg.saki.kiban.entity.type.hologram.render.HologramRenderer;
import gg.saki.kiban.v26_2.hologram.DisplayHologramRenderer;
import gg.saki.kiban.v26_2.util.CraftBridge;
import lombok.Getter;
import net.minecraft.util.Mth;
import net.minecraft.world.scores.TeamColor;
import java.util.Optional;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.entity.ai.EntityAI;
import gg.saki.kiban.entity.type.npc.NPC;
import gg.saki.kiban.entity.type.npc.NPCMainHand;
import gg.saki.kiban.entity.type.npc.NPCModelPart;
import gg.saki.kiban.entity.type.npc.NPCPose;
import gg.saki.kiban.util.item.ItemPart;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import org.bukkit.Bukkit;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.MainHand;

import java.lang.reflect.Field;
import java.util.Locale;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author ROH0N
 */
public class KibanEntityAI implements EntityAI {

    private final Map<Integer, Mannequin> mannequins = new ConcurrentHashMap<>();

    private final Map<Integer, Integer> npcIdsByEntityId = new ConcurrentHashMap<>();

    private final Map<Integer, Set<UUID>> glowTeamViewers = new ConcurrentHashMap<>();

    private static final float ROTATION_EPSILON = 0.5f;

    private static final int GLOWING_FLAG = 1 << 6;

    private static final Scoreboard GLOW_SCOREBOARD = new Scoreboard();

    private static final EntityDataAccessor<Byte> SHARED_FLAGS = resolveSharedFlags();

    @Override
    public void sendNPCCreatePacket(Player player, NPC npc) {

        if (!Bukkit.isPrimaryThread()) {
            Bukkit.getServer().getScheduler().runTask(Kiban.getInstance(), () -> this.sendNPCCreatePacket(player, npc));
            return;
        }

        Mannequin mannequin = this.getOrCreateMannequin(npc);

        if (mannequin == null) {
            return;
        }

        this.applyAppearance(mannequin, npc);

        player.showEntity(Kiban.getInstance(), mannequin);

        this.applyGlow(player, npc, mannequin);

        if (npc.isSwing()) {
            mannequin.swingMainHand();
        }
    }

    @Override
    public void sendNPCUpdatePacket(Player player, NPC npc) {
    }

    @Override
    public void sendNPCRefreshPacket(Player player, NPC npc) {
        this.sendNPCCreatePacket(player, npc);
    }

    @Override
    public void sendNPCDestroyPacket(Player player, NPC npc) {
        Mannequin mannequin = this.mannequins.get(npc.getId());

        if (mannequin == null) {
            return;
        }

        if (!Bukkit.isPrimaryThread()) {
            Bukkit.getServer().getScheduler().runTask(Kiban.getInstance(), () -> this.sendNPCDestroyPacket(player, npc));
            return;
        }

        player.hideEntity(Kiban.getInstance(), mannequin);
    }

    @Override
    public void hideNameTag(Player player, NPC npc) {
    }

    @Override
    public void sendNPCAppearanceUpdate(NPC npc) {
        Mannequin mannequin = this.mannequins.get(npc.getId());

        if (mannequin == null || !mannequin.isValid()) {
            return;
        }

        if (!Bukkit.isPrimaryThread()) {
            Bukkit.getServer().getScheduler().runTask(Kiban.getInstance(), () -> this.sendNPCAppearanceUpdate(npc));
            return;
        }

        this.applyAppearance(mannequin, npc);
    }

    @Override
    public void rotateNPC(Player player, NPC npc, float yaw, float pitch, boolean headOnly) {
        Mannequin mannequin = this.mannequins.get(npc.getId());

        if (mannequin == null || !mannequin.isValid()) {
            return;
        }

        if (!this.isNearestViewer(player, npc)) {
            return;
        }

        if (this.isFacing(mannequin, yaw, pitch, headOnly)) {
            return;
        }

        if (!Bukkit.isPrimaryThread()) {
            Bukkit.getServer().getScheduler().runTask(
                    Kiban.getInstance(),
                    () -> this.applyRotation(mannequin, yaw, pitch, headOnly)
            );
            return;
        }

        this.applyRotation(mannequin, yaw, pitch, headOnly);
    }

    @Override
    public void swingNPC(Player player, NPC npc) {
        Mannequin mannequin = this.mannequins.get(npc.getId());

        if (mannequin == null || !mannequin.isValid() || !npc.isSwing()) {
            return;
        }

        if (!this.isNearestViewer(player, npc)) {
            return;
        }

        if (!Bukkit.isPrimaryThread()) {
            Bukkit.getServer().getScheduler().runTask(Kiban.getInstance(), () -> {
                if (mannequin.isValid()) {
                    mannequin.swingMainHand();
                }
            });
            return;
        }

        mannequin.swingMainHand();
    }

    @Override
    public void sendNPCGlowUpdate(NPC npc) {
        Mannequin mannequin = this.mannequins.get(npc.getId());

        if (mannequin == null || !mannequin.isValid()) {
            return;
        }

        if (!Bukkit.isPrimaryThread()) {
            Bukkit.getServer().getScheduler().runTask(Kiban.getInstance(), () -> this.sendNPCGlowUpdate(npc));
            return;
        }

        boolean flipped = mannequin.isGlowing() != npc.isGlowing();

        mannequin.setGlowing(npc.isGlowing());

        if (flipped) {
            Bukkit.getServer().getScheduler().runTask(
                    Kiban.getInstance(),
                    () -> this.applyGlowToViewers(npc, mannequin)
            );
            return;
        }

        this.applyGlowToViewers(npc, mannequin);
    }

    private void applyGlowToViewers(NPC npc, Mannequin mannequin) {

        if (!mannequin.isValid()) {
            return;
        }

        for (Player viewer : npc.getAllViewers()) {
            this.applyGlow(viewer, npc, mannequin);
        }
    }

    @Override
    public void sendNPCGlowUpdate(Player player, NPC npc) {
        Mannequin mannequin = this.mannequins.get(npc.getId());

        if (player == null || mannequin == null || !mannequin.isValid()) {
            return;
        }

        if (!Bukkit.isPrimaryThread()) {
            Bukkit.getServer().getScheduler().runTask(Kiban.getInstance(), () -> this.sendNPCGlowUpdate(player, npc));
            return;
        }

        this.applyGlow(player, npc, mannequin);
    }

    private void applyGlow(Player player, NPC npc, Mannequin mannequin) {

        if (player == null || !player.isOnline()) {
            return;
        }

        NamedTextColor color = npc.getGlowColor(player);

        PlayerTeam team = new PlayerTeam(GLOW_SCOREBOARD, this.glowTeamName(npc));
        Set<UUID> holders = this.glowTeamViewers.computeIfAbsent(npc.getId(), id -> ConcurrentHashMap.newKeySet());

        if (color == null) {
            if (holders.remove(player.getUniqueId())) {
                this.send(player, ClientboundSetPlayerTeamPacket.createRemovePacket(team));
            }
        } else {
            this.applyTeamColor(team, color);
            team.getPlayers().add(mannequin.getUniqueId().toString());

            this.send(player, ClientboundSetPlayerTeamPacket.createAddOrModifyPacket(team, true));

            holders.add(player.getUniqueId());
        }

        boolean glowing = color != null;

        if (glowing != mannequin.isGlowing()) {
            this.send(player, this.sharedFlagsPacket(mannequin, glowing));
        }
    }

    private String glowTeamName(NPC npc) {
        return "kk_glow_" + npc.getId();
    }

    private Packet<?> sharedFlagsPacket(Mannequin mannequin, boolean glowing) {
        net.minecraft.world.entity.Entity handle = CraftBridge.handle(mannequin);

        byte flags = 0;

        for (int bit = 0; bit < 8; bit++) {
            if (handle.getSharedFlag(bit)) {
                flags |= (byte) (1 << bit);
            }
        }

        flags = (byte) (glowing ? flags | GLOWING_FLAG : flags & ~GLOWING_FLAG);

        return new ClientboundSetEntityDataPacket(
                mannequin.getEntityId(),
                Collections.singletonList(this.sharedFlagsValue(flags))
        );
    }

    private SynchedEntityData.DataValue<Byte> sharedFlagsValue(byte flags) {
        return SHARED_FLAGS != null
                ? SynchedEntityData.DataValue.create(SHARED_FLAGS, flags)
                : new SynchedEntityData.DataValue<>(0, EntityDataSerializers.BYTE, flags);
    }

    @SuppressWarnings("unchecked")
    private static EntityDataAccessor<Byte> resolveSharedFlags() {
        try {
            Field field = net.minecraft.world.entity.Entity.class.getDeclaredField("DATA_SHARED_FLAGS_ID");
            field.setAccessible(true);

            return (EntityDataAccessor<Byte>) field.get(null);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    private void applyTeamColor(PlayerTeam team, NamedTextColor color) {
        try {
            team.setColor(Optional.of(TeamColor.valueOf(color.toString().toUpperCase(Locale.ROOT))));
        } catch (IllegalArgumentException e) {
            team.setColor(Optional.of(TeamColor.WHITE));
        }
    }

    private void send(Player player, Packet<?> packet) {
        CraftBridge.handle(player).connection.send(packet);
    }

    private boolean isFacing(Mannequin mannequin, float yaw, float pitch, boolean headOnly) {
        net.minecraft.world.entity.decoration.Mannequin handle = this.handle(mannequin);

        if (Math.abs(Mth.degreesDifference(handle.getYHeadRot(), yaw)) >= ROTATION_EPSILON) {
            return false;
        }

        return headOnly || Math.abs(mannequin.getLocation().getPitch() - pitch) < ROTATION_EPSILON;
    }

    private void applyRotation(Mannequin mannequin, float yaw, float pitch, boolean headOnly) {

        if (!mannequin.isValid()) {
            return;
        }

        net.minecraft.world.entity.decoration.Mannequin handle = this.handle(mannequin);

        handle.setYHeadRot(yaw);

        if (!headOnly) {
            mannequin.setRotation(yaw, pitch);
            handle.setYBodyRot(yaw);
        }
    }

    @Override
    public void removeNPCEntity(NPC npc) {
        Mannequin mannequin = this.mannequins.remove(npc.getId());

        if (mannequin == null) {
            return;
        }

        this.npcIdsByEntityId.remove(mannequin.getEntityId());
        this.glowTeamViewers.remove(npc.getId());

        if (Bukkit.isPrimaryThread()) {
            mannequin.remove();
            return;
        }

        Bukkit.getServer().getScheduler().runTask(Kiban.getInstance(), mannequin::remove);
    }

    @Override
    public NPC getNPCByEntityId(int entityId) {
        Integer npcId = this.npcIdsByEntityId.get(entityId);

        if (npcId == null) {
            return null;
        }

        gg.saki.kiban.entity.Entity entity = Kiban.getInstance()
                .getModule(EntityModule.class)
                .getEntityById(npcId);

        return (entity instanceof NPC) ? (NPC) entity : null;
    }

    private Mannequin getOrCreateMannequin(NPC npc) {
        Mannequin existing = this.mannequins.get(npc.getId());

        if (existing != null && existing.isValid()) {
            return existing;
        }

        if (existing != null) {
            this.npcIdsByEntityId.remove(existing.getEntityId());
        }

        if (!Bukkit.isPrimaryThread()) {
            Bukkit.getServer().getScheduler().runTask(Kiban.getInstance(), () -> this.getOrCreateMannequin(npc));
            return null;
        }

        Location location = npc.getLocation();

        if (location.getWorld() == null) {
            return null;
        }

        Mannequin mannequin = location.getWorld().spawn(location, Mannequin.class, spawned -> {
            spawned.setPersistent(false);
            spawned.setVisibleByDefault(false);
            spawned.setInvulnerable(true);
            spawned.setGravity(false);
            spawned.setCollidable(false);
            spawned.setSilent(true);
            spawned.setCustomNameVisible(false);
        });

        this.mannequins.put(npc.getId(), mannequin);
        this.npcIdsByEntityId.put(mannequin.getEntityId(), npc.getId());

        return mannequin;
    }

    private void applyAppearance(Mannequin mannequin, NPC npc) {
        Location current = mannequin.getLocation();
        Location target = npc.getLocation();

        if (!current.getWorld().equals(target.getWorld()) || current.distanceSquared(target) > 1.0E-4) {
            mannequin.teleport(target);
        }

        net.minecraft.world.entity.decoration.Mannequin handle = this.handle(mannequin);

        handle.setProfile(ResolvableProfile.createResolved(npc.getProfile()));

        mannequin.setGlowing(npc.isGlowing());
        mannequin.setImmovable(npc.isImmovable());
        mannequin.setMainHand(npc.getMainHand() == NPCMainHand.LEFT ? MainHand.LEFT : MainHand.RIGHT);

        handle.setPose(this.toNmsPose(npc.getPose()));

        handle.setHideDescription(npc.isHideDescription());
        handle.setDescription(this.toDescription(npc.getDescription()));

        Set<NPCModelPart> hidden = npc.getHiddenModelParts();
        byte layers = 0;

        for (PlayerModelPart part : PlayerModelPart.values()) {
            if (!hidden.contains(this.toNpcModelPart(part))) {
                layers |= (byte) part.getMask();
            }
        }

        handle.getEntityData().set(Avatar.DATA_PLAYER_MODE_CUSTOMISATION, layers);

        EntityEquipment equipment = mannequin.getEquipment();

        if (equipment != null) {
            equipment.setItemInMainHand(npc.getEquipment(ItemPart.HAND));
            equipment.setHelmet(npc.getEquipment(ItemPart.HELMET));
            equipment.setChestplate(npc.getEquipment(ItemPart.CHESTPLATE));
            equipment.setLeggings(npc.getEquipment(ItemPart.LEGGINGS));
            equipment.setBoots(npc.getEquipment(ItemPart.BOOTS));
        }
    }

    private boolean isNearestViewer(Player player, NPC npc) {
        Location location = npc.getLocation();

        if (!player.getWorld().equals(location.getWorld())) {
            return false;
        }

        double distance = player.getLocation().distanceSquared(location);

        for (UUID uuid : npc.getViewers()) {

            if (uuid.equals(player.getUniqueId())) {
                continue;
            }

            Player viewer = Bukkit.getServer().getPlayer(uuid);

            if (viewer == null || !viewer.isOnline() || !viewer.getWorld().equals(location.getWorld())) {
                continue;
            }

            if (viewer.getLocation().distanceSquared(location) < distance) {
                return false;
            }
        }

        return true;
    }

    private net.minecraft.world.entity.decoration.Mannequin handle(Mannequin mannequin) {
        return (net.minecraft.world.entity.decoration.Mannequin) CraftBridge.handle(mannequin);
    }

    private Pose toNmsPose(NPCPose pose) {

        if (pose == null) {
            return Pose.STANDING;
        }

        switch (pose) {
            case SNEAKING:
                return Pose.CROUCHING;
            case SWIMMING:
                return Pose.SWIMMING;
            case FALL_FLYING:
                return Pose.FALL_FLYING;
            case SLEEPING:
                return Pose.SLEEPING;
            default:
                return Pose.STANDING;
        }
    }

    private Component toDescription(String description) {

        if (description == null || description.isEmpty()) {
            return net.minecraft.world.entity.decoration.Mannequin.DEFAULT_DESCRIPTION;
        }

        Component[] lines = CraftBridge.fromString(description);

        return lines.length == 0 ? net.minecraft.world.entity.decoration.Mannequin.DEFAULT_DESCRIPTION : lines[0];
    }

    private NPCModelPart toNpcModelPart(PlayerModelPart part) {
        switch (part) {
            case CAPE:
                return NPCModelPart.CAPE;
            case JACKET:
                return NPCModelPart.JACKET;
            case LEFT_SLEEVE:
                return NPCModelPart.LEFT_SLEEVE;
            case RIGHT_SLEEVE:
                return NPCModelPart.RIGHT_SLEEVE;
            case LEFT_PANTS_LEG:
                return NPCModelPart.LEFT_PANTS_LEG;
            case RIGHT_PANTS_LEG:
                return NPCModelPart.RIGHT_PANTS_LEG;
            default:
                return NPCModelPart.HAT;
        }
    }

    @Override
    public void handleEntityViewerTick(gg.saki.kiban.entity.Entity entity) {
        Set<UUID> players = ConcurrentHashMap.newKeySet();

        for (org.bukkit.entity.Entity nearbyEntity : entity.getLocation().getWorld().getNearbyEntities(
                entity.getLocation(),
                NPC.TRACKING_DISTANCE,
                NPC.TRACKING_DISTANCE,
                NPC.TRACKING_DISTANCE
        )) {
            if (!(nearbyEntity instanceof Player)) {
                continue;
            }

            Player it = (Player) nearbyEntity;

            if (it.isDead() || !it.isOnline()) {
                continue;
            }

            if (entity.isSelfHandledViewing()) {
                if (!entity.getSelfHandledViewers().contains(it.getUniqueId())) {
                    continue;
                }
                players.add(it.getUniqueId());
                if (entity.getViewers().contains(it.getUniqueId())) {
                    continue;
                }
                entity.getViewers().add(it.getUniqueId());
                entity.sendCreatePacket(it);
                continue;
            }

            if (!entity.getViewers().contains(it.getUniqueId())) {
                entity.getViewers().add(it.getUniqueId());
                entity.sendCreatePacket(it);
            }
            players.add(it.getUniqueId());
        }

        entity.getViewers().stream().filter(it -> !players.contains(it)).forEach(uuid -> {
            Player player = Bukkit.getServer().getPlayer(uuid);
            if (player == null || !player.isOnline()) {
                entity.getViewers().remove(uuid);
                return;
            }
            if (player.getWorld().equals(entity.getLocation().getWorld())
                    && player.getLocation().distanceSquared(entity.getLocation()) <= NPC.TRACKING_DISTANCE * NPC.TRACKING_DISTANCE) {
                return;
            }
            entity.getViewers().remove(uuid);
            entity.sendDestroyPacket(player);
        });
    }


    @Getter private final HologramRenderer hologramRenderer =
            new DisplayHologramRenderer();
}
