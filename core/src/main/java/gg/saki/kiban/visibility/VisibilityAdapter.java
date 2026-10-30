package gg.saki.kiban.visibility;

import org.bukkit.entity.Player;

public interface VisibilityAdapter {

    boolean isAbleToSee(Player player, Player target);
}
