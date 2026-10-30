package gg.saki.kiban.v1_21_R7;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundRotateHeadPacket;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import sun.misc.Unsafe;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

public final class ReflectivePackets {

    private static final Unsafe UNSAFE;
    private static final Field ROTATE_HEAD_ENTITY_ID;
    private static final Field ROTATE_HEAD_Y_HEAD_ROT;
    private static final Field ANIMATE_ENTITY_ID;
    private static final Field ANIMATE_ACTION;
    private static final Field ENTITY_EVENT_ENTITY_ID;
    private static final Field ENTITY_EVENT_EVENT_ID;
    private static final Field PASSENGERS_VEHICLE;
    private static final Field PASSENGERS_PASSENGERS;

    static {
        try {
            Field unsafeField = Unsafe.class.getDeclaredField("theUnsafe");
            unsafeField.setAccessible(true);
            UNSAFE = (Unsafe) unsafeField.get(null);

            ROTATE_HEAD_ENTITY_ID = firstField(ClientboundRotateHeadPacket.class, int.class, null);
            ROTATE_HEAD_Y_HEAD_ROT = firstField(ClientboundRotateHeadPacket.class, byte.class, null);

            ANIMATE_ENTITY_ID = firstField(ClientboundAnimatePacket.class, int.class, null);
            ANIMATE_ACTION = firstField(ClientboundAnimatePacket.class, int.class, ANIMATE_ENTITY_ID);

            ENTITY_EVENT_ENTITY_ID = firstField(ClientboundEntityEventPacket.class, int.class, null);
            ENTITY_EVENT_EVENT_ID = firstField(ClientboundEntityEventPacket.class, byte.class, null);

            PASSENGERS_VEHICLE = fieldByNameOrFirst(ClientboundSetPassengersPacket.class, "vehicle", int.class, null);
            PASSENGERS_PASSENGERS = fieldByNameOrFirst(ClientboundSetPassengersPacket.class, "passengers", int[].class, null);
        } catch (Throwable t) {
            throw new RuntimeException("ReflectivePackets failed to bind NMS packet fields — Spigot internals may have shifted.", t);
        }
    }

    private ReflectivePackets() {}

    public static Packet<?> headRotation(int entityId, byte yHeadRot) {
        try {
            ClientboundRotateHeadPacket p = (ClientboundRotateHeadPacket) UNSAFE.allocateInstance(ClientboundRotateHeadPacket.class);
            ROTATE_HEAD_ENTITY_ID.setInt(p, entityId);
            ROTATE_HEAD_Y_HEAD_ROT.setByte(p, yHeadRot);
            return p;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static Packet<?> animate(int entityId, int action) {
        try {
            ClientboundAnimatePacket p = (ClientboundAnimatePacket) UNSAFE.allocateInstance(ClientboundAnimatePacket.class);
            ANIMATE_ENTITY_ID.setInt(p, entityId);
            ANIMATE_ACTION.setInt(p, action);
            return p;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static Packet<?> entityEvent(int entityId, byte eventId) {
        try {
            ClientboundEntityEventPacket p = (ClientboundEntityEventPacket) UNSAFE.allocateInstance(ClientboundEntityEventPacket.class);
            ENTITY_EVENT_ENTITY_ID.setInt(p, entityId);
            ENTITY_EVENT_EVENT_ID.setByte(p, eventId);
            return p;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static Packet<?> passengers(int vehicleId, int[] passengerIds) {
        try {
            ClientboundSetPassengersPacket p = (ClientboundSetPassengersPacket) UNSAFE.allocateInstance(ClientboundSetPassengersPacket.class);
            PASSENGERS_VEHICLE.setInt(p, vehicleId);
            PASSENGERS_PASSENGERS.set(p, passengerIds);
            return p;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static Packet<?> playerInfoUpdate(
            java.util.EnumSet<net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Action> actions,
            com.mojang.authlib.GameProfile profile,
            int ping,
            net.minecraft.world.level.GameType gameMode,
            net.minecraft.network.chat.Component displayName,
            boolean listed
    ) {
        try {
            net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket packet =
                    new net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket(actions, java.util.Collections.emptyList());

            net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Entry entry =
                    new net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Entry(
                            profile.id(),
                            profile,
                            listed,
                            ping,
                            gameMode,
                            displayName,
                            false,
                            0,
                            null
                    );

            Field entries = net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.class.getDeclaredField("entries");
            entries.setAccessible(true);
            entries.set(packet, java.util.Collections.singletonList(entry));
            return packet;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Field firstField(Class<?> owner, Class<?> type, Field skip) {
        for (Field f : owner.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            if (f.getType() != type) continue;
            if (skip != null && (f == skip || f.equals(skip))) continue;
            f.setAccessible(true);
            return f;
        }
        throw new RuntimeException("No " + type.getName() + " field on " + owner.getName());
    }

    private static Field fieldByNameOrFirst(Class<?> owner, String name, Class<?> fallbackType, Field skip) {
        try {
            Field f = owner.getDeclaredField(name);
            f.setAccessible(true);
            return f;
        } catch (NoSuchFieldException ignored) {
            return firstField(owner, fallbackType, skip);
        }
    }
}
