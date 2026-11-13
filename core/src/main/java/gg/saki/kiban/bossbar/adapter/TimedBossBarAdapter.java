package gg.saki.kiban.bossbar.adapter;

import gg.saki.kiban.util.TimeUtil;
import lombok.Getter;

import java.util.concurrent.TimeUnit;

/**
 * @author ROH0N
 */
public abstract class TimedBossBarAdapter implements BossBarAdapter {

    @Getter private final long duration;
    private volatile long endsAt;

    public TimedBossBarAdapter(long duration, TimeUnit unit) {
        this.duration = Math.max(1L, unit.toMillis(duration));
        this.restart();
    }

    public void onFinish() {
    }

    public void restart() {
        this.endsAt = System.currentTimeMillis() + this.duration;
    }

    public long getRemaining() {
        return Math.max(0L, this.endsAt - System.currentTimeMillis());
    }

    public String getTimeLeft() {
        return TimeUtil.formatIntoMMSS(this.getRemaining() + 999L);
    }

    public boolean isExpired() {
        return this.getRemaining() <= 0L;
    }
}
