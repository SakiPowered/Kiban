package gg.saki.kiban.entity.animation.type;

import gg.saki.kiban.entity.Entity;
import gg.saki.kiban.entity.animation.ParticleAnimation;
import gg.saki.kiban.util.ParticleMath;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;

/**
 * @author ROH0N
 */
public class VortexAnimation extends ParticleAnimation {

    private static final int ARMS = 3;
    private static final int RISE_TICKS = 40;
    private static final double HEIGHT = 2.2;

    public VortexAnimation(NamedTextColor color) {
        super("VORTEX", "Vortex", color);
    }

    @Override
    public void draw(Entity entity, Location location, int tick) {
        double progress = (tick % RISE_TICKS) / (double) RISE_TICKS;
        double radius = 0.15 + progress * 0.65;

        for (int i = 0; i < ARMS; i++) {
            double angle = tick * 0.35 + TAU / ARMS * i;

            this.dust(this.offset(location, ParticleMath.cos(angle) * radius, progress * HEIGHT, ParticleMath.sin(angle) * radius), (float) (1.1 - progress * 0.5));
        }
    }

}
