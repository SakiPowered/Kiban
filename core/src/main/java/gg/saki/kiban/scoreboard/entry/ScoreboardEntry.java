package gg.saki.kiban.scoreboard.entry;

import gg.saki.kiban.util.bukkit.ChatUtil;
import gg.saki.kiban.util.bukkit.ScoreboardUtil;
import gg.saki.kiban.util.Pair;
import lombok.Data;
import net.kyori.adventure.text.Component;
import org.bukkit.scoreboard.Team;
import org.bukkit.scoreboard.Score;
import gg.saki.kiban.scoreboard.Scoreboard;

import java.lang.reflect.Method;

@Data
public class ScoreboardEntry {

    private String text;
    private final int position;
    private final Scoreboard scoreboard;

    private Team team;

    private final String score;

    public ScoreboardEntry(String text, int position, Scoreboard scoreboard) {
        this.text = text;
        this.position = position;
        this.scoreboard = scoreboard;
        this.score = this.scoreboard.getUniqueId(this.position);

        this.setup();
    }

    public void setup() {

        String name = (this.score.length() > 16) ? this.score.substring(0, 16) : this.score;

        Team team = this.scoreboard.getScoreboard().getTeam(name);
        if (team == null) {
            team = this.scoreboard.getScoreboard().registerNewTeam(name);
        }

        if (team.getEntries() == null || team.getEntries().isEmpty() || !team.getEntries().contains(this.score)) {
            team.addEntry(this.score);
        }

        if (!this.scoreboard.getEntries().contains(this)) {
            this.scoreboard.getEntries().add(this);
        }

        this.team = team;
    }

    public void send(int position) {

        Score score = this.scoreboard.getObjective().getScore(this.score);

        if (this.setComponentPrefix(ChatUtil.translate(this.text))) {
            score.setScore(position);
            return;
        }

        Pair<String, String> split = ScoreboardUtil.splitPrefixAndSuffix(ScoreboardUtil.translate(this.text));

        this.team.setPrefix(split.getFirst());
        this.team.setSuffix(split.getSecond());

        score.setScore(position);
    }

    private static Method COMPONENT_PREFIX;
    private static boolean COMPONENT_PREFIX_LOOKED_UP;

    private boolean setComponentPrefix(Component prefix) {
        if (!COMPONENT_PREFIX_LOOKED_UP) {
            COMPONENT_PREFIX_LOOKED_UP = true;
            try {
                COMPONENT_PREFIX = Team.class.getMethod("prefix", Component.class);
            } catch (Throwable ignored) {
            }
        }

        if (COMPONENT_PREFIX == null) {
            return false;
        }

        try {
            COMPONENT_PREFIX.invoke(this.team, prefix);
            this.team.setSuffix("");
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public void destroy() {
        this.scoreboard.getScores().remove(this.score);
        this.scoreboard.getScoreboard().resetScores(this.score);
    }
}
