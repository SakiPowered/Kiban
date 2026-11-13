package gg.saki.kiban.timer;

import lombok.Data;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * @author ROH0N
 */
@Data
public abstract class Timer<T extends TimerType> extends BukkitRunnable {

    private long duration;
    private final T type;

    private long paused = 0L;
    private long expiresAt;

    protected long remainingTicks;

    public Timer(long duration, T type) {
        this.duration = duration;
        this.type = type;
        this.expiresAt = System.currentTimeMillis() + duration;
        this.remainingTicks = duration / 50L;
    }

    public long getRemaining() {
        if (this.paused != 0L) {
            return this.paused;
        }

        return this.expiresAt - System.currentTimeMillis();
    }

    public void setRemaining(long value) {
        this.duration = value;
        this.expiresAt = System.currentTimeMillis() + value;
        this.remainingTicks = value / 50L;
    }

    public boolean isPaused() {
        return this.paused != 0L;
    }

    public void setPaused(boolean value) {
        if (value) {
            if (this.paused != 0L) {
                return;
            }

            this.paused = this.getRemaining();
        } else {

            if (this.paused == 0L) {
                return;
            }

            this.setRemaining(this.paused);
            this.paused = 0L;
        }
    }
}
