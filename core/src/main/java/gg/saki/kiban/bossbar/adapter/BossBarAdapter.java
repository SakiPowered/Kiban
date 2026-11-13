package gg.saki.kiban.bossbar.adapter;

import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.entity.Player;

/**
 * @author ROH0N
 */
public interface BossBarAdapter {

    String getTitle(Player player);

    default double getProgress(Player player) {
        return 1.0;
    }

    default BarColor getColor(Player player) {
        return BarColor.WHITE;
    }

    default BarStyle getStyle(Player player) {
        return BarStyle.SOLID;
    }

    default boolean isVisible(Player player) {
        return true;
    }
}
