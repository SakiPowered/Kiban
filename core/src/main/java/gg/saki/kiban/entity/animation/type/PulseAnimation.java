package gg.saki.kiban.entity.animation.type;

import gg.saki.kiban.entity.Entity;
import gg.saki.kiban.entity.animation.ParticleAnimation;
import gg.saki.kiban.util.ParticleMath;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;

/**
 * @author ROH0N
 */
public class PulseAnimation extends ParticleAnimation {

    private static final int PERIOD = 30;
    private static final int EXPAND_TICKS = 12;
    private static final int POINTS = 14;
    private static final double MAX_RADIUS = 1.4;

    public PulseAnimation(NamedTextColor color) {
        super("PULSE", "Pulse", color);
    }

    @Override
    public void draw(Entity entity, Location location, int tick) {
        int phase = tick % PERIOD;

        if (phase >= EXPAND_TICKS) {
            return;
        }

        double progress = (phase + 1) / (double) EXPAND_TICKS;
        double radius = 0.2 + (MAX_RADIUS - 0.2) * (1 - Math.pow(1 - progress, 2));
        float scale = (float) (1.3 - progress * 0.8);

        for (int i = 0; i < POINTS; i++) {
            double angle = TAU / POINTS * i;

            this.dust(this.offset(location, ParticleMath.cos(angle) * radius, 0.1, ParticleMath.sin(angle) * radius), scale);
        }
    }

}
