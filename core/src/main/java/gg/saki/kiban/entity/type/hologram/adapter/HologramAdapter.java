package gg.saki.kiban.entity.type.hologram.adapter;

import org.bukkit.entity.Player;
import java.util.HashMap;

public interface HologramAdapter {

    HashMap<String, Object> resolve(Player player);

}
