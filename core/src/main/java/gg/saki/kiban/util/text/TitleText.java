package gg.saki.kiban.util.text;

import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.format.TextColor;

import java.util.function.IntFunction;

/**
 * @author ROH0N
 */
@UtilityClass
public class TitleText {

    public String escape(char c) {
        return c == '<' || c == '\\' ? "\\" + c : String.valueOf(c);
    }

    public String escape(String text) {
        StringBuilder builder = new StringBuilder(text.length());

        for (char c : text.toCharArray()) {
            builder.append(escape(c));
        }

        return builder.toString();
    }

    public String color(String text, String decoration, TextColor color) {
        return decoration + "<" + color.asHexString() + ">" + escape(text);
    }

    public String colorEach(String text, String decoration, IntFunction<TextColor> color) {
        StringBuilder builder = new StringBuilder(decoration);
        TextColor last = null;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            if (!Character.isWhitespace(c)) {
                TextColor current = color.apply(i);

                if (!current.equals(last)) {
                    builder.append("<").append(current.asHexString()).append(">");
                    last = current;
                }
            }

            builder.append(escape(c));
        }

        return builder.toString();
    }

    public TextColor sample(TextColor[] colors, double progress) {
        if (colors.length == 1) {
            return colors[0];
        }

        double position = (progress - Math.floor(progress)) * colors.length;
        int from = (int) position % colors.length;
        int to = (from + 1) % colors.length;

        return TextColor.lerp((float) (position - Math.floor(position)), colors[from], colors[to]);
    }

}
