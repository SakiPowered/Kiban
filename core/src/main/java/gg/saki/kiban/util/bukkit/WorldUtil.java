package gg.saki.kiban.util.bukkit;

import lombok.experimental.UtilityClass;
import org.apache.commons.lang.WordUtils;
import org.bukkit.World;

import java.util.HashMap;
import java.util.Map;

/**
 * @author ROH0N
 */
@UtilityClass
public class WorldUtil {

    private final Map<World.Environment, String> displayNames = new HashMap<>();

    static {
        for (World.Environment environment : World.Environment.values()) {
            displayNames.put(environment, WordUtils.capitalizeFully(environment.name().toLowerCase().replace("_", " ")));
        }
    }

    public String getDisplayName(World world) {
        String displayName = displayNames.get(world.getEnvironment());
        return displayName != null ? displayName : world.getEnvironment().name();
    }

    public String getDisplayName(World.Environment environment) {
        String displayName = displayNames.get(environment);
        return displayName != null ? displayName : environment.name();
    }

}
