package gg.saki.kiban.util.bukkit;

import net.kyori.adventure.text.format.NamedTextColor;
import lombok.experimental.UtilityClass;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

/**
 * @author ROH0N
 */
@UtilityClass
public class TextSplitter {

    private final Pattern STRIP_COLOR_PATTERN = Pattern.compile("(?i)\u00A7[0-9A-FK-OR]");

    public String stripColor(String input) {
        return STRIP_COLOR_PATTERN.matcher(input).replaceAll("");
    }

    public List<String> split(int length, int firstLineLength, String text, String linePrefix, String wordSuffix) {
        if (text.length() <= length) {
            return new ArrayList<>(Collections.singletonList(linePrefix + text));
        }

        List<String> lines = new ArrayList<>();
        String[] split = text.split(" ");
        StringBuilder builder = new StringBuilder(linePrefix);

        splitLoop:
        for (int i = 0; i < split.length; i++) {
            int lineLength = (i == 0) ? firstLineLength : length;
            String sequenceAtIndex = split[i];
            int sequenceAtIndexLen = stripColor(sequenceAtIndex).length();

            if (sequenceAtIndexLen > lineLength) {
                String remainingSequence = sequenceAtIndex;

                while (stripColor(remainingSequence).length() >= lineLength) {
                    String substring = remainingSequence.substring(0, lineLength);
                    remainingSequence = remainingSequence.substring(lineLength - 1, remainingSequence.length());
                    lines.add(substring);
                }

                if (!remainingSequence.isEmpty()) {
                    builder.append(remainingSequence);
                    builder.append(wordSuffix);
                }

                continue splitLoop;
            }

            if (builder.length() + sequenceAtIndexLen >= lineLength) {
                lines.add(builder.toString());
                builder = new StringBuilder(linePrefix);
            }

            builder.append(sequenceAtIndex);
            builder.append(wordSuffix);

            if (i == split.length - 1) {
                builder.replace(builder.length() - wordSuffix.length(), builder.length(), "");
            }
        }

        if (builder.length() > 0) {
            lines.add(builder.toString());
        }

        return lines;
    }

    public List<String> split(int length, String text) {
        return split(length, length, text, ColorUtil.legacy(NamedTextColor.GRAY), " ");
    }

    public List<String> split(String text) {
        return split(32, 32, text, ColorUtil.legacy(NamedTextColor.GRAY), " ");
    }

    public List<String> split(int length, int firstLineLength, String text) {
        return split(length, firstLineLength, text, ColorUtil.legacy(NamedTextColor.GRAY), " ");
    }
}
