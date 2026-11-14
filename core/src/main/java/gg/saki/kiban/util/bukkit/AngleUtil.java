package gg.saki.kiban.util.bukkit;

import lombok.experimental.UtilityClass;
import org.bukkit.block.BlockFace;
import java.util.EnumMap;
import java.util.Map;

/**
 * @author ROH0N
 */
@UtilityClass
public class AngleUtil {

    private final BlockFace[] RADIAL = {
            BlockFace.WEST,
            BlockFace.NORTH_WEST,
            BlockFace.NORTH,
            BlockFace.NORTH_EAST,
            BlockFace.EAST,
            BlockFace.SOUTH_EAST,
            BlockFace.SOUTH,
            BlockFace.SOUTH_WEST
    };

    private final Map<BlockFace, Integer> NOTCHES = new EnumMap<>(BlockFace.class);

    static {
        for (int i = 0; i < RADIAL.length; i++) {
            NOTCHES.put(RADIAL[i], i);
        }
    }

    public BlockFace yawToFace(float yaw) {
        return RADIAL[Math.round(yaw / 45.0F) & 0x7];
    }

    public int faceToYaw(BlockFace face) {
        return wrapAngle(45 * NOTCHES.getOrDefault(face, 0));
    }

    private int wrapAngle(int angle) {
        int wrappedAngle = angle;

        while (wrappedAngle <= -180) {
            wrappedAngle += 360;
        }

        while (wrappedAngle > 180) {
            wrappedAngle -= 360;
        }

        return wrappedAngle;
    }

    public byte yawToBytes(float yaw) {
        return (byte) (int) (yaw * 256.0f / 360.0f);
    }

    public float opposite(float value) {
        if (value <= 0) {
            return Math.abs(value);
        }

        return -value;
    }

    public boolean isDirectional(BlockFace face) {
        return face.getModX() != 0 && face.getModZ() != 0;
    }
}
