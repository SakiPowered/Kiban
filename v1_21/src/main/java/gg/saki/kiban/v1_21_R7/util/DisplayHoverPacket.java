package gg.saki.kiban.v1_21_R7.util;

import gg.saki.kiban.v1_21_R7.util.CraftBridge;
import lombok.experimental.UtilityClass;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Display;
import org.bukkit.entity.Player;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * @author ROH0N
 */
@UtilityClass
public class DisplayHoverPacket {

    private final EntityDataAccessor<Integer> INTERPOLATION_START =
            accessor("DATA_TRANSFORMATION_INTERPOLATION_START_DELTA_TICKS_ID", EntityDataSerializers.INT, 0);
    private final EntityDataAccessor<Integer> INTERPOLATION_DURATION =
            accessor("DATA_TRANSFORMATION_INTERPOLATION_DURATION_ID", EntityDataSerializers.INT, 1);
    private final EntityDataAccessor<Vector3fc> TRANSLATION =
            accessor("DATA_TRANSLATION_ID", EntityDataSerializers.VECTOR3, 0);
    private final EntityDataAccessor<Vector3fc> SCALE =
            accessor("DATA_SCALE_ID", EntityDataSerializers.VECTOR3, 1);


    public void send(Player player, int entityId, Vector3f translation, Vector3f scale, int ticks) {
        if (INTERPOLATION_START == null || INTERPOLATION_DURATION == null || TRANSLATION == null || SCALE == null) {
            return;
        }

        List<SynchedEntityData.DataValue<?>> values = List.of(
                SynchedEntityData.DataValue.create(INTERPOLATION_START, 0),
                SynchedEntityData.DataValue.create(INTERPOLATION_DURATION, ticks),
                SynchedEntityData.DataValue.create(TRANSLATION, translation),
                SynchedEntityData.DataValue.create(SCALE, scale));

        CraftBridge.handle(player).connection.send(new ClientboundSetEntityDataPacket(entityId, values));
    }

    @SuppressWarnings("unchecked")
    private <T> EntityDataAccessor<T> accessor(String name, EntityDataSerializer<T> serializer, int ordinal) {
        try {
            Field field = Display.class.getDeclaredField(name);
            field.setAccessible(true);
            return (EntityDataAccessor<T>) field.get(null);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }

        try {
            List<EntityDataAccessor<?>> matches = new ArrayList<>();
            for (Field field : Display.class.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) || field.getType() != EntityDataAccessor.class) {
                    continue;
                }
                field.setAccessible(true);
                EntityDataAccessor<?> accessor = (EntityDataAccessor<?>) field.get(null);
                if (accessor.serializer() == serializer) {
                    matches.add(accessor);
                }
            }
            matches.sort(Comparator.comparingInt(EntityDataAccessor::id));
            return ordinal < matches.size() ? (EntityDataAccessor<T>) matches.get(ordinal) : null;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }
}
