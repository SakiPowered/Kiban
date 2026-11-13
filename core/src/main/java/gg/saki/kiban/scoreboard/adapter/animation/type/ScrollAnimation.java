package gg.saki.kiban.scoreboard.adapter.animation.type;

import gg.saki.kiban.scoreboard.adapter.animation.FrameAnimation;
import gg.saki.kiban.util.text.TitleText;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ROH0N
 */
public class ScrollAnimation extends FrameAnimation {

    public ScrollAnimation(String text, String style, int width) {
        this(text, style, width, "   ");
    }

    public ScrollAnimation(String text, String style, int width, String separator) {
        super(3L, new ArrayList<>());

        this.getFrames().addAll(this.frames(text, style, width, separator));
    }

    private List<String> frames(String text, String style, int width, String separator) {
        List<String> frames = new ArrayList<>();

        if (text.length() <= width) {
            frames.add(style + TitleText.escape(text));
            return frames;
        }

        String loop = text + separator;
        String doubled = loop + loop;

        for (int i = 0; i < loop.length(); i++) {
            frames.add(style + TitleText.escape(doubled.substring(i, i + width)));
        }

        return frames;
    }

}
