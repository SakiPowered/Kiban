package gg.saki.kiban.entity.animation.type;

import gg.saki.kiban.entity.Entity;
import gg.saki.kiban.entity.animation.ParticleAnimation;
import gg.saki.kiban.util.ParticleMath;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;

import java.util.concurrent.ThreadLocalRandom;

/**
 * @author ROH0N
 */
public class AuraAnimation extends ParticleAnimation {

    private static final int SPARKS = 2;
    private static final double RADIUS = 0.55;
    private static final double HEIGHT = 2.0;

    public AuraAnimation(NamedTextColor color) {
        super("AURA", "Aura", color);
    }

    @Override
    public void draw(Entity entity, Location location, int tick) {
        ThreadLocalRandom random = ThreadLocalRandom.current();

        for (int i = 0; i < SPARKS; i++) {
            double angle = random.nextDouble(TAU);
            double radius = RADIUS * (0.7 + random.nextDouble(0.3));

            this.dust(this.offset(location, ParticleMath.cos(angle) * radius, random.nextDouble(HEIGHT), ParticleMath.sin(angle) * radius), (float) random.nextDouble(0.4, 1.0));
        }
    }

}
