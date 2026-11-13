package gg.saki.kiban.util.hologram;

import gg.saki.kiban.util.bukkit.ColorUtil;
import lombok.experimental.UtilityClass;

/**
 * @author ROH0N
 */
@UtilityClass
public class TextMetrics {

    public final double BLOCKS_PER_PIXEL = 0.025;

    public final int ROW_PIXELS = 10;

    private final int DEFAULT_ADVANCE = 6;


    public int width(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }

        int widest = 0;
        int row = 0;
        boolean bold = false;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            if (c == ColorUtil.COLOR_CHAR && i + 1 < text.length()) {
                char code = Character.toLowerCase(text.charAt(++i));
                if (code == 'l') {
                    bold = true;
                } else if (code == 'r' || code == 'x' || Character.digit(code, 16) >= 0) {
                    bold = false;
                }
                continue;
            }

            if (c == '\n') {
                widest = Math.max(widest, row);
                row = 0;
                continue;
            }

            if (Character.isLowSurrogate(c)) {
                continue;
            }

            row += advance(c) + (bold ? 1 : 0);
        }

        return Math.max(widest, row);
    }

    private int advance(char c) {
        switch (c) {
            case '!':
            case '\'':
            case ',':
            case '.':
            case ':':
            case ';':
            case '|':
            case 'i':
                return 2;
            case '`':
            case 'l':
                return 3;
            case ' ':
            case '"':
            case '(':
            case ')':
            case '*':
            case 'I':
            case '[':
            case ']':
            case 't':
                return 4;
            case '<':
            case '>':
            case 'f':
            case 'k':
            case '{':
            case '}':
                return 5;
            case '@':
            case '~':
                return 7;
            default:
                return DEFAULT_ADVANCE;
        }
    }
}
