package gg.saki.kiban.entity.type.hologram.render;

import org.bukkit.Location;
import org.bukkit.entity.Player;

/**
 * @author ROH0N
 */
public interface LineHandle {

    boolean isValid();

    int getEntityId();

    void teleport(Location location);

    void showTo(Player player);

    void hideFrom(Player player);

    void remove();
}
