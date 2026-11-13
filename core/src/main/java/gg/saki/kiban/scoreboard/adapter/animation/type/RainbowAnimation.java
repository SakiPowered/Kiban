package gg.saki.kiban.scoreboard.adapter.animation.type;

import net.kyori.adventure.text.format.TextColor;

/**
 * @author ROH0N
 */
public class RainbowAnimation extends GradientAnimation {

    public static final TextColor[] COLORS = {
            TextColor.color(0xFF5555),
            TextColor.color(0xFFAA00),
            TextColor.color(0xFFFF55),
            TextColor.color(0x55FF55),
            TextColor.color(0x55FFFF),
            TextColor.color(0x5555FF),
            TextColor.color(0xFF55FF)
    };

    public RainbowAnimation(String text) {
        this(text, "<b>");
    }

    public RainbowAnimation(String text, String decoration) {
        super(text, decoration, 40, COLORS);
    }

}
