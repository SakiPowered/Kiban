package gg.saki.kiban.nametag.adapter;

import gg.saki.kiban.nametag.entry.NameTagEntry;
import org.bukkit.entity.Player;
import java.util.List;

/**
 * @author ROH0N
 */
public interface NameTagAdapter {

    NameTagEntry getEntry(Player player, Player target);
    List<String> getLunarEntry(Player player, Player target);

    default boolean showHealth(Player player) {
        return false;
    }

}
