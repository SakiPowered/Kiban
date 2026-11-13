package gg.saki.kiban.timer.player;

import gg.saki.kiban.timer.TimerType;
import org.bukkit.entity.Player;

/**
 * @author ROH0N
 */
public abstract class PlayerTimerType extends TimerType {

    public abstract int getScoreboardPriority();

    public abstract void onTimerAdd(Player player, long duration);
    public abstract void onTimerRemove(Player player);
    public abstract void onTimerExpire(Player player);
}
