package gg.saki.kiban.entity.type.hologram.render;

import org.bukkit.Location;
import org.bukkit.entity.Player;

/**
 * @author ROH0N
 */
public interface HologramRenderer {

    LineHandle spawnText(Location location, LineSpec spec);

    LineHandle spawnItem(Location location, LineSpec spec);

    void applyText(LineHandle handle, LineSpec spec);

    void applyItem(LineHandle handle, LineSpec spec);

    default LineHandle spawnHitbox(Location location, float width, float height) {
        return null;
    }

    default void applyHitbox(LineHandle handle, float width, float height) {
    }

    default void sendHover(LineHandle handle, Player player, LineSpec spec, float factor, int ticks) {
    }

    default boolean supportsTransforms() {
        return true;
    }
}
