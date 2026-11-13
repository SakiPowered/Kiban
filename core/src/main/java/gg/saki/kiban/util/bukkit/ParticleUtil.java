package gg.saki.kiban.util.bukkit;

import lombok.experimental.UtilityClass;
import org.apache.commons.lang.WordUtils;
import org.bukkit.Particle;
import org.bukkit.Registry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * @author ROH0N
 */
@UtilityClass
public class ParticleUtil {

    private final Map<Particle, String> particles = new HashMap<>();
    private final Map<String, Particle> particlesByName = new HashMap<>();

    static {
        for (Particle particle : Registry.PARTICLE_TYPE) {
            String key = particle.getKey().getKey();

            particles.put(particle, WordUtils.capitalizeFully(key.replace('_', ' ')));
            particlesByName.put(key, particle);
            particlesByName.put(key.replace("_", ""), particle);
        }
    }

    public String getName(Particle particle) {
        return particles.get(particle);
    }

    public Particle getByName(String name) {
        return particlesByName.get(name.toLowerCase(Locale.ROOT).replace(' ', '_'));
    }

    public List<Particle> getAllParticles() {
        return new ArrayList<>(particles.keySet());
    }
}
