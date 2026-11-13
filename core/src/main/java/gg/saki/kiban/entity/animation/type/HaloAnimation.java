package gg.saki.kiban.entity.animation.type;

import gg.saki.kiban.entity.Entity;
import gg.saki.kiban.entity.animation.ParticleAnimation;
import gg.saki.kiban.util.ParticleMath;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;

/**
 * @author ROH0N
 */
public class HaloAnimation extends ParticleAnimation {

    private static final int POINTS = 8;
    private static final double RADIUS = 0.35;
    private static final double HEIGHT = 2.15;

    public HaloAnimation(NamedTextColor color) {
        super("HALO", "Halo", color);
    }

    @Override
    public void draw(Entity entity, Location location, int tick) {
        double spin = tick * 0.05;
        double bob = ParticleMath.sin(tick * 0.1) * 0.03;

        for (int i = 0; i < POINTS; i++) {
            double angle = spin + TAU / POINTS * i;

            this.dust(this.offset(location, ParticleMath.cos(angle) * RADIUS, HEIGHT + bob, ParticleMath.sin(angle) * RADIUS), 0.6F);
        }
    }

}
