package gg.saki.kiban.bossbar.adapter;

import org.bukkit.entity.Player;

import java.util.concurrent.TimeUnit;

/**
 * @author ROH0N
 */
public abstract class CountdownBossBarAdapter extends TimedBossBarAdapter {

    public CountdownBossBarAdapter(long duration, TimeUnit unit) {
        super(duration, unit);
    }

    @Override
    public double getProgress(Player player) {
        return (double) this.getRemaining() / this.getDuration();
    }
}
