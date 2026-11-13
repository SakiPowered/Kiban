package gg.saki.kiban.entity.type.hologram.adapter;

import org.bukkit.entity.Player;
import java.util.HashMap;

/**
 * @author ROH0N
 */
public interface HologramAdapter {

    HashMap<String, Object> resolve(Player player);

}
