package gg.saki.kiban.entity.animation.type;

import gg.saki.kiban.entity.Entity;
import gg.saki.kiban.entity.animation.ParticleAnimation;
import gg.saki.kiban.util.ParticleMath;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;

/**
 * @author ROH0N
 */
public class CrownAnimation extends ParticleAnimation {

    private static final int SPIKES = 5;
    private static final double RADIUS = 0.3;
    private static final double BASE = 2.0;

    public CrownAnimation(NamedTextColor color) {
        super("CROWN", "Crown", color);
    }

    @Override
    public void draw(Entity entity, Location location, int tick) {
        double spin = tick * 0.03;

        for (int i = 0; i < SPIKES; i++) {
            double angle = spin + TAU / SPIKES * i;
            double between = angle + Math.PI / SPIKES;

            double x = ParticleMath.cos(angle) * RADIUS;
            double z = ParticleMath.sin(angle) * RADIUS;
            double height = 0.12 + 0.08 * ParticleMath.sin(tick * 0.15 + i * 1.25);

            this.dust(this.offset(location, x, BASE, z), 0.5F);
            this.dust(this.offset(location, ParticleMath.cos(between) * RADIUS, BASE, ParticleMath.sin(between) * RADIUS), 0.5F);
            this.dust(this.offset(location, x, BASE + height, z), 0.7F);
        }
    }

}
