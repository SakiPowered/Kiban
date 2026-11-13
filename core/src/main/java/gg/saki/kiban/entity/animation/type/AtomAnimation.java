package gg.saki.kiban.entity.animation.type;

import gg.saki.kiban.entity.Entity;
import gg.saki.kiban.entity.animation.ParticleAnimation;
import gg.saki.kiban.util.ParticleMath;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;

/**
 * @author ROH0N
 */
public class AtomAnimation extends ParticleAnimation {

    private static final int ORBITS = 3;
    private static final int TRAIL = 2;
    private static final double RADIUS = 0.85;
    private static final double CENTER = 1.0;
    private static final double TILT = Math.toRadians(60);

    public AtomAnimation(NamedTextColor color) {
        super("ATOM", "Atom", color);
    }

    @Override
    public void draw(Entity entity, Location location, int tick) {
        double turn = tick * 0.02;

        for (int orbit = 0; orbit < ORBITS; orbit++) {
            double yaw = turn + TAU / ORBITS * orbit;

            for (int trail = 0; trail <= TRAIL; trail++) {
                double angle = (tick - trail) * 0.22 + orbit * 1.3;

                // flat circle, tilted up then turned around the body
                double x = ParticleMath.cos(angle) * RADIUS;
                double z = ParticleMath.sin(angle) * RADIUS;

                double y = -z * ParticleMath.sin(TILT);
                z = z * ParticleMath.cos(TILT);

                double dx = x * ParticleMath.cos(yaw) + z * ParticleMath.sin(yaw);
                double dz = -x * ParticleMath.sin(yaw) + z * ParticleMath.cos(yaw);

                this.dust(this.offset(location, dx, CENTER + y, dz), 0.9F - trail * 0.25F);
            }
        }
    }

}
