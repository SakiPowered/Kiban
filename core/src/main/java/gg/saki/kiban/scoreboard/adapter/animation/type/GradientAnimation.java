package gg.saki.kiban.scoreboard.adapter.animation.type;

import gg.saki.kiban.scoreboard.adapter.animation.FrameAnimation;
import gg.saki.kiban.util.text.TitleText;
import net.kyori.adventure.text.format.TextColor;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ROH0N
 */
public class GradientAnimation extends FrameAnimation {

    public GradientAnimation(String text, TextColor... colors) {
        this(text, "<b>", 30, colors);
    }

    public GradientAnimation(String text, String decoration, int steps, TextColor... colors) {
        super(2L, new ArrayList<>());

        this.getFrames().addAll(this.frames(text, decoration, steps, colors));
    }

    private List<String> frames(String text, String decoration, int steps, TextColor[] colors) {
        List<String> frames = new ArrayList<>();
        int length = Math.max(1, text.length());

        for (int step = 0; step < steps; step++) {
            double offset = -(double) step / steps;

            frames.add(TitleText.colorEach(text, decoration, it -> TitleText.sample(colors, (double) it / length + offset)));
        }

        return frames;
    }

}
