package gg.saki.kiban.timer;

import lombok.Data;
import org.bukkit.Material;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * @author ROH0N
 */
@Data
public abstract class TimerType {

    private JavaPlugin plugin;

    public abstract String getId();
    public abstract Material getIcon();
    public abstract long getDuration();

    public abstract String getScoreboardText();

    public boolean isScoreboardDisplay() {
        return true;
    }
}
