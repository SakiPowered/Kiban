package gg.saki.kiban.scoreboard.adapter.animation.type;

import gg.saki.kiban.scoreboard.adapter.animation.FrameAnimation;
import gg.saki.kiban.util.text.TitleText;
import net.kyori.adventure.text.format.TextColor;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ROH0N
 */
public class ShineAnimation extends FrameAnimation {

    public ShineAnimation(String text, TextColor color, TextColor shine) {
        this(text, color, shine, "<b>", 40);
    }

    public ShineAnimation(String text, TextColor color, TextColor shine, String decoration, int rest) {
        super(2L, new ArrayList<>());

        this.getFrames().addAll(this.frames(text, color, shine, decoration, rest));
    }

    private List<String> frames(String text, TextColor color, TextColor shine, String decoration, int rest) {
        List<String> frames = new ArrayList<>();
        TextColor glow = TextColor.lerp(0.5F, color, shine);

        String normal = TitleText.color(text, decoration, color);
        String lit = TitleText.color(text, decoration, shine);

        for (int i = 0; i < rest; i++) {
            frames.add(normal);
        }

        for (int position = -1; position <= text.length(); position++) {
            int center = position;

            frames.add(TitleText.colorEach(text, decoration, it -> {
                int distance = Math.abs(it - center);
                return distance == 0 ? shine : distance == 1 ? glow : color;
            }));
        }

        for (int i = 0; i < 2; i++) {
            frames.add(lit);
            frames.add(lit);
            frames.add(normal);
            frames.add(normal);
        }

        return frames;
    }

}
