package gg.saki.kiban.scoreboard.adapter;

import gg.saki.kiban.scoreboard.adapter.animation.ScoreboardAnimation;
import lombok.Data;
import org.bukkit.entity.Player;
import java.util.ArrayList;
import java.util.List;

/**
 * @author ROH0N
 */
@Data
public class ScoreboardAdapterBuilder {

    private String title = "Default";
    private List<String> lines = new ArrayList<>();
    private long interval = 100L;

    private ScoreboardAnimation animation = null;

    public void addLine(String text) {
        this.lines.add(text);
    }

    public ScoreboardAdapter build() {

        return new ScoreboardAdapter() {
            private final ScoreboardAnimation animation = ScoreboardAdapterBuilder.this.animation;

            @Override
            public ScoreboardAnimation getAnimation() {
                return this.animation;
            }

            @Override
            public String getTitle(Player player) {
                return ScoreboardAdapterBuilder.this.title;
            }

            @Override
            public List<String> getScores(Player player) {
                return ScoreboardAdapterBuilder.this.lines;
            }

            @Override
            public long getUpdateInterval() {
                return ScoreboardAdapterBuilder.this.interval;
            }
        };

    }

}
