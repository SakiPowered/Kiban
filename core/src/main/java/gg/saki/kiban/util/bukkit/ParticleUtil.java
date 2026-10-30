package gg.saki.kiban.util.bukkit;

import lombok.experimental.UtilityClass;
import org.apache.commons.lang.WordUtils;
import org.bukkit.Effect;

import java.lang.IllegalArgumentException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@UtilityClass
public class ParticleUtil {

    private final Map<Effect, String> particles = new HashMap<>();
    private final Map<String, Effect> particlesByName = new HashMap<>();

    static {

        for (Effect effect : Effect.values()) {
            if (effect.getType() == Effect.Type.VISUAL) {
                particles.put(effect, WordUtils.capitalizeFully(effect.name().toLowerCase().replace("_", " ")));
                particlesByName.put(effect.name().toLowerCase(), effect);
            }
        }

    }

    public String getName(Effect effect) {

        if (effect.getType() != Effect.Type.VISUAL) {
            throw new IllegalArgumentException("Effect is not a particle!");
        }

        return particles.get(effect);
    }

    public Effect getByName(String name) {
        return particlesByName.get(name.toLowerCase());
    }

    public List<Effect> getAllParticles() {
        return new ArrayList<>(particles.keySet());
    }

}
