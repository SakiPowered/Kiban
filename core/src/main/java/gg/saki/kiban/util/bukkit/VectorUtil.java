package gg.saki.kiban.util.bukkit;

import lombok.experimental.UtilityClass;
import org.bukkit.util.Vector;

/**
 * @author ROH0N
 */
@UtilityClass
public class VectorUtil {

    public float convertYawFromVectors(Vector a, Vector b) {
        double dx = a.getX() - b.getX();
        double dz = a.getZ() - b.getZ();

        float angle = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;

        if (angle < 0.0F) {
            angle += 360.0F;
        }

        return angle;
    }

}
