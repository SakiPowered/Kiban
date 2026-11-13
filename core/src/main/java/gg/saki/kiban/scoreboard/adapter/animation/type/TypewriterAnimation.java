package gg.saki.kiban.scoreboard.adapter.animation.type;

import gg.saki.kiban.scoreboard.adapter.animation.FrameAnimation;
import gg.saki.kiban.util.text.TitleText;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ROH0N
 */
public class TypewriterAnimation extends FrameAnimation {

    public static final String DEFAULT_CURSOR = "<gray>_";

    public TypewriterAnimation(String text, String style) {
        this(text, style, DEFAULT_CURSOR, 30);
    }

    public TypewriterAnimation(String text, String style, String cursor, int hold) {
        super(2L, new ArrayList<>());

        this.getFrames().addAll(this.frames(text, style, cursor, hold));
    }

    private List<String> frames(String text, String style, String cursor, int hold) {
        List<String> frames = new ArrayList<>();

        String full = style + TitleText.escape(text);
        String blank = "<reset>" + cursor.replaceAll("<[^>]*>", "").replaceAll(".", " ");

        for (int i = 0; i <= text.length(); i++) {
            frames.add(style + TitleText.escape(text.substring(0, i)) + "<reset>" + cursor);
        }

        for (int i = 0; i < hold; i++) {
            frames.add(full + ((i / 4) % 2 == 0 ? "<reset>" + cursor : blank));
        }

        for (int i = text.length() - 1; i >= 0; i--) {
            frames.add(style + TitleText.escape(text.substring(0, i)) + "<reset>" + cursor);
        }

        return frames;
    }

}
