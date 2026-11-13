package gg.saki.kiban.scoreboard.adapter;

import gg.saki.kiban.scoreboard.adapter.animation.ScoreboardAnimation;
import org.apache.commons.lang.StringUtils;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * @author ROH0N
 */
public interface ScoreboardAdapter {

    String BAR = "<gray><st>" + StringUtils.repeat(" ", 30) + "</st></gray>";

    ScoreboardAnimation getAnimation();

    String getTitle(Player player);

    List<String> getScores(Player player);

    default long getUpdateInterval() {
        return 100L;
    }
}
