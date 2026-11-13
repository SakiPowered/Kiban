package gg.saki.kiban.scoreboard.adapter.animation.type;

import gg.saki.kiban.scoreboard.adapter.animation.FrameAnimation;
import gg.saki.kiban.util.text.TitleText;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ROH0N
 */
public class ArrowsAnimation extends FrameAnimation {

    private static final int[] DISTANCES = {3, 2, 1, 0, 0, 0, 0, 1, 2, 3, 3, 3};

    public ArrowsAnimation(String text, String style, String arrowStyle) {
        this(text, style, arrowStyle, "»", "«");
    }

    public ArrowsAnimation(String text, String style, String arrowStyle, String left, String right) {
        super(3L, new ArrayList<>());

        this.getFrames().addAll(this.frames(text, style, arrowStyle, left, right));
    }

    private List<String> frames(String text, String style, String arrowStyle, String left, String right) {
        List<String> frames = new ArrayList<>();
        String title = style + TitleText.escape(text);

        for (int distance : DISTANCES) {
            String outer = " ".repeat(3 - distance);
            String inner = " ".repeat(distance + 1);

            frames.add("<reset>" + outer + arrowStyle + TitleText.escape(left) + "<reset>" + inner
                    + title
                    + "<reset>" + inner + arrowStyle + TitleText.escape(right) + "<reset>" + outer);
        }

        return frames;
    }

}
