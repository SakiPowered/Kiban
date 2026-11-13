package gg.saki.kiban.scoreboard.adapter.animation.type;

import gg.saki.kiban.scoreboard.adapter.animation.FrameAnimation;
import gg.saki.kiban.util.text.TitleText;
import net.kyori.adventure.text.format.TextColor;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ROH0N
 */
public class FlashAnimation extends FrameAnimation {

    public FlashAnimation(String text, TextColor color, TextColor flash) {
        this(text, color, flash, "<b>", 3, 30);
    }

    public FlashAnimation(String text, TextColor color, TextColor flash, String decoration, int flashes, int rest) {
        super(2L, new ArrayList<>());

        this.getFrames().addAll(this.frames(text, color, flash, decoration, flashes, rest));
    }

    private List<String> frames(String text, TextColor color, TextColor flash, String decoration, int flashes, int rest) {
        List<String> frames = new ArrayList<>();

        String normal = TitleText.color(text, decoration, color);
        String lit = TitleText.color(text, decoration, flash);

        for (int i = 0; i < flashes; i++) {
            frames.add(lit);
            frames.add(lit);
            frames.add(normal);
            frames.add(normal);
        }

        for (int i = 0; i < rest; i++) {
            frames.add(normal);
        }

        return frames;
    }

}
