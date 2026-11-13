package gg.saki.kiban.timer.custom;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.timer.Timer;
import gg.saki.kiban.timer.TimerModule;
import gg.saki.kiban.timer.event.TimerExpireEvent;
import lombok.Data;
import org.bukkit.Bukkit;

/**
 * @author ROH0N
 */
@Data
public class CustomTimer extends Timer<CustomTimerType> {

    private String id;
    private String text;

    public CustomTimer(long duration, String id, String text, boolean display) {
        super(duration, new CustomTimerType(id, duration, text, display));
        this.id = id;
        this.text = text;
    }

    @Override
    public void run() {
        if (this.isPaused()) {
            return;
        }

        if (--this.remainingTicks > 0L) {
            return;
        }

        Kiban.getInstance().getModule(TimerModule.class).removeCustomTimer(this.id);

        Bukkit.getServer().getPluginManager().callEvent(new TimerExpireEvent(this.getType()));
    }
}
