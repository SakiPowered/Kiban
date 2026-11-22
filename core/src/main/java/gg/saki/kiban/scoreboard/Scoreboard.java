package gg.saki.kiban.scoreboard;

import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import io.papermc.paper.scoreboard.numbers.NumberFormat;
import net.kyori.adventure.text.format.NamedTextColor;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.scoreboard.adapter.ScoreboardAdapter;
import gg.saki.kiban.scoreboard.adapter.animation.ScoreboardAnimation;
import gg.saki.kiban.scoreboard.entry.ScoreboardEntry;
import gg.saki.kiban.util.bukkit.ColorUtil;
import gg.saki.kiban.util.bukkit.ChatUtil;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

/**
 * @author ROH0N
 */
@Getter
public class Scoreboard {

    private final List<String> scores = new ArrayList<>();
    private final List<ScoreboardEntry> entries = new ArrayList<>();

    private final Objective objective;
    private final org.bukkit.scoreboard.Scoreboard scoreboard;

    @Setter private List<String> lines = new ArrayList<>();

    private volatile String lastTitle = null;

    public Scoreboard(Player player) {
        this.scoreboard = player.getScoreboard();
        Objective existing = this.scoreboard.getObjective("Kiban");

        if (existing != null) {
            existing.unregister();
        }

        this.objective = this.scoreboard.registerNewObjective("Kiban", "dummy");

        this.objective.numberFormat(NumberFormat.blank());
        this.objective.setDisplaySlot(DisplaySlot.SIDEBAR);
        this.objective.displayName(Component.empty());
    }

    public void destroy() {
        this.entries.forEach(ScoreboardEntry::destroy);
        this.objective.unregister();
    }

    public void update(Player player) {
        ScoreboardModule module = Kiban.getInstance().getModule(ScoreboardModule.class);
        ScoreboardAdapter adapter = module.getAdapter();
        ScoreboardAnimation animation = module.getAnimation();

        if (adapter == null) {
            return;
        }

        Objective objective = this.objective;

        String title;
        if (animation != null) {
            title = animation.getTitle();
        } else {
            title = adapter.getTitle(player);
        }

        List<String> scores = new ArrayList<>(adapter.getScores(player));

        if (title != null && !title.equals(this.lastTitle)) {
            objective.displayName(ChatUtil.translate(title));
            this.lastTitle = title;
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
        String score = ColorUtil.getLegacyCodeByIndex(position) + ColorUtil.legacy(NamedTextColor.WHITE);

        while (this.scores.contains(score)) {
            score = score + ColorUtil.getLegacyCodeByIndex(position) + ColorUtil.legacy(NamedTextColor.WHITE);
        }

        if (score.length() > 16) {
            return this.getUniqueId(position);
        }

        this.scores.add(score);

        return score;
    }
}
