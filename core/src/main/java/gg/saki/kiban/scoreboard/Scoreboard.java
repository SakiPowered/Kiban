package gg.saki.kiban.scoreboard;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.scoreboard.adapter.ScoreboardAdapter;
import gg.saki.kiban.scoreboard.entry.ScoreboardEntry;
import gg.saki.kiban.util.bukkit.ColorUtil;
import gg.saki.kiban.util.bukkit.ScoreboardUtil;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

public class Scoreboard {

    private final List<String> scores = new ArrayList<>();
    private final List<ScoreboardEntry> entries = new ArrayList<>();

    private final Objective objective;
    private final org.bukkit.scoreboard.Scoreboard scoreboard;

    private List<String> lines = new ArrayList<>();

    public Scoreboard(Player player) {
        this.scoreboard = player.getScoreboard();
        Objective existing = this.scoreboard.getObjective("Kiban");

        if (existing != null) {
            existing.unregister();
        }

        this.objective = this.scoreboard.registerNewObjective("Kiban", "dummy");

        Kiban.getAI().getNmsAI().hideScoreNumbers(this.objective);

        this.objective.setDisplaySlot(DisplaySlot.SIDEBAR);
        this.objective.setDisplayName("");
    }

    public void destroy() {
        this.entries.forEach(ScoreboardEntry::destroy);
        this.objective.unregister();
    }

    public void update(Player player) {

        ScoreboardAdapter adapter = Kiban.getInstance().getModule(ScoreboardModule.class).getAdapter();
        if (adapter == null) {
            return;
        }

        Objective objective = this.objective;

        String title;
        if (adapter.getAnimation() != null) {
            title = adapter.getAnimation().getTitle();
        } else {
            title = adapter.getTitle(player);
        }

        title = ScoreboardUtil.translate(title);

        List<String> scores = new ArrayList<>(adapter.getScores(player));

        if (!objective.getDisplayName().equals(title)) {
            objective.setDisplayName(title);
        }

        if (scores.isEmpty()) {
            this.entries.forEach(ScoreboardEntry::destroy);
            this.entries.clear();
            return;
        }

        if (scores.size() > 15) {
            scores = scores.subList(0, 15);
        }

        if (this.entries.size() > scores.size()) {
            IntStream.range(scores.size(), this.entries.size())
                    .mapToObj(this::getEntryByPosition)
                    .forEach(entry -> {
                        if (entry != null) {
                            entry.destroy();
                        }
                    });
        }

        this.lines = scores;

        List<String> reversedScores = new ArrayList<>(scores);
        Collections.reverse(reversedScores);

        for (int i = 0; i < reversedScores.size(); i++) {
            this.sendEntry(i, reversedScores.get(i));
        }
    }

    private void sendEntry(int index, String line) {

        String text = line;
        ScoreboardEntry entry = this.getEntryByPosition(index);

        if (entry == null) {
            entry = new ScoreboardEntry(text, index, this);
        }

        entry.setText(text);
        entry.setup();
        entry.send(index + 1);
    }

    private ScoreboardEntry getEntryByPosition(int position) {
        return (position >= this.entries.size()) ? null : this.entries.get(position);
    }

    public String getUniqueId(int position) {

        String score = ColorUtil.getChatColorByIndex(position).toString() + ChatColor.WHITE;

        while (this.scores.contains(score)) {
            score = score + ColorUtil.getChatColorByIndex(position).toString() + ChatColor.WHITE;
        }

        if (score.length() > 16) {
            return this.getUniqueId(position);
        }

        this.scores.add(score);

        return score;
    }

    public List<String> getScores() {
        return scores;
    }

    public List<ScoreboardEntry> getEntries() {
        return entries;
    }

    public Objective getObjective() {
        return objective;
    }

    public org.bukkit.scoreboard.Scoreboard getScoreboard() {
        return scoreboard;
    }

    public List<String> getLines() {
        return lines;
    }

    public void setLines(List<String> lines) {
        this.lines = lines;
    }
}
