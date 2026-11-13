package gg.saki.kiban.entity.animation.type;

import gg.saki.kiban.entity.Entity;
import gg.saki.kiban.entity.animation.ParticleAnimation;
import gg.saki.kiban.util.ParticleMath;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;

/**
 * @author ROH0N
 */
public class WingsAnimation extends ParticleAnimation {

    // x is out from the spine, y is up from the shoulders
    private static final double[][] SHAPE = {
            {0.15, 0.05}, {0.3, 0.15}, {0.45, 0.3}, {0.6, 0.45}, {0.75, 0.55},
            {0.7, 0.3}, {0.62, 0.1}, {0.5, -0.1}, {0.35, -0.25}, {0.2, -0.3},
            {0.45, 0.05}, {0.35, -0.05}
    };

    private static final double SHOULDERS = 1.35;
    private static final double BACK = 0.3;

    public WingsAnimation(NamedTextColor color) {
        super("WINGS", "Wings", color);
    }

    @Override
    public void draw(Entity entity, Location location, int tick) {

        if (tick % 2 != 0) {
            return;
        }

        double yaw = Math.toRadians(location.getYaw());
        double flap = Math.toRadians(20 + 15 * ParticleMath.sin(tick * 0.12));

        double rightX = -ParticleMath.cos(yaw);
        double rightZ = -ParticleMath.sin(yaw);
        double backX = ParticleMath.sin(yaw);
        double backZ = -ParticleMath.cos(yaw);

        for (int side = -1; side <= 1; side += 2) {
            for (double[] point : SHAPE) {
                double out = point[0] * ParticleMath.cos(flap);
                double back = BACK + point[0] * ParticleMath.sin(flap);

                double dx = rightX * out * side + backX * back;
                double dz = rightZ * out * side + backZ * back;

                this.dust(this.offset(location, dx, SHOULDERS + point[1], dz), 0.6F);
            }
        }
    }

}
