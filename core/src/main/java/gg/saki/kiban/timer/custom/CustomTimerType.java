package gg.saki.kiban.timer.custom;

import gg.saki.kiban.timer.TimerType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.Material;

/**
 * @author ROH0N
 */
@Getter
@AllArgsConstructor
public class CustomTimerType extends TimerType {

    private final String id;
    private long duration;
    private final String scoreboardText;
    private final boolean scoreboardDisplay;

    @Override
    public Material getIcon() {
        return null;
    }
}
