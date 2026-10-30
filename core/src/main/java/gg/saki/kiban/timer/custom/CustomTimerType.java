package gg.saki.kiban.timer.custom;

import gg.saki.kiban.timer.TimerType;
import org.bukkit.Material;

public class CustomTimerType extends TimerType {

    private final String id;
    private long duration;
    private final String scoreboardText;
    private final boolean scoreboardDisplay;

    public CustomTimerType(String id, long duration, String scoreboardText, boolean scoreboardDisplay) {
        this.id = id;
        this.duration = duration;
        this.scoreboardText = scoreboardText;
        this.scoreboardDisplay = scoreboardDisplay;
    }

    @Override
    public String getId() {
        return this.id;
    }

    @Override
    public Material getIcon() {
        return null;
    }

    @Override
    public long getDuration() {
        return this.duration;
    }

    @Override
    public String getScoreboardText() {
        return this.scoreboardText;
    }

    @Override
    public boolean isScoreboardDisplay() {
        return this.scoreboardDisplay;
    }
}
