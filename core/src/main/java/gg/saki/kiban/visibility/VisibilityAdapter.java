package gg.saki.kiban.visibility;

import org.bukkit.entity.Player;

/**
 * @author ROH0N
 */
public interface VisibilityAdapter {

    boolean isAbleToSee(Player player, Player target);
}
