package gg.saki.kiban.util.text;

import net.kyori.adventure.text.format.NamedTextColor;
import java.util.Arrays;

import gg.saki.kiban.util.UnicodeUtil;
import org.apache.commons.lang.StringUtils;

/**
 * @author ROH0N
 */
public class ProgressBarBuilder {

    private final int steps;
    private char character;
    private String completedColor;
    private String uncompletedColor;
    private final int max;

    public ProgressBarBuilder(int steps, char character, String completedColor, String uncompletedColor) {
        this.steps = steps;
        this.character = character;
        this.completedColor = completedColor;
        this.uncompletedColor = uncompletedColor;
        this.max = this.steps * 10;
    }

    public ProgressBarBuilder(int steps, char character, String completedColor) {
        this(steps, character, completedColor, "§c");
    }

    public ProgressBarBuilder(int steps, char character) {
        this(steps, character, "§a", "§c");
    }

    public ProgressBarBuilder(int steps) {
        this(steps, UnicodeUtil.BLOCK, "§a", "§c");
    }

    public ProgressBarBuilder() {
        this(10, UnicodeUtil.BLOCK, "§a", "§c");
    }

    public String build(double percentage) {

        double current = percentage;
        String[] steps = new String[this.steps];

        Arrays.fill(steps, this.uncompletedColor + this.character);

        if (current > this.max) {
            current = (double) this.steps;
        } else {
            current = (percentage / this.max) * this.max;
        }

        String[] blocks = new String[this.steps];

        Arrays.fill(blocks, this.uncompletedColor + this.character);

        for (int i = 0; i < (int) current; i++) {
            blocks[i] = this.completedColor + this.character;
        }

        return StringUtils.join(blocks);
    }

    public double percentage(int value, int goal) {
        if (value > goal) {
            return 100.0;
        } else {
            return (double) value / (double) goal * 100.0;
        }
    }

    public NamedTextColor colorPercentage(double percentage) {
        if (percentage >= 100.0) {
            return NamedTextColor.GREEN;
        } else if (percentage >= 30.0) {
            return NamedTextColor.YELLOW;
        } else {
            return NamedTextColor.RED;
        }
    }
}
