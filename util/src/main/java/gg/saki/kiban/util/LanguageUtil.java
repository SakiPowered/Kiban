package gg.saki.kiban.util;

import lombok.experimental.UtilityClass;

import java.util.HashMap;
import java.util.Map;

/**
 * @author ROH0N
 */
@UtilityClass
public class LanguageUtil {

    public final char[] STANDARD = "abcdefghijklmnopqrstuvwxyz".toCharArray();

    public final Map<Character, String> STANDARD_GALACTIC = new HashMap<>();

    static {
        STANDARD_GALACTIC.put('a', "ᔑ");
        STANDARD_GALACTIC.put('b', "ʖ");
        STANDARD_GALACTIC.put('c', "ᓵ");
        STANDARD_GALACTIC.put('d', "↸");
        STANDARD_GALACTIC.put('e', "ᒷ");
        STANDARD_GALACTIC.put('f', "⎓");
        STANDARD_GALACTIC.put('g', "⊣");
        STANDARD_GALACTIC.put('h', "⍑");
        STANDARD_GALACTIC.put('i', "╎");
        STANDARD_GALACTIC.put('j', "⋮");
        STANDARD_GALACTIC.put('k', "ꖌ");
        STANDARD_GALACTIC.put('l', "ꖎ");
        STANDARD_GALACTIC.put('m', "ᒲ");
        STANDARD_GALACTIC.put('n', "リ");
        STANDARD_GALACTIC.put('o', "フ");
        STANDARD_GALACTIC.put('p', "!¡");
        STANDARD_GALACTIC.put('q', "ᑑ");
        STANDARD_GALACTIC.put('r', "∷");
        STANDARD_GALACTIC.put('s', "ᓭ");
        STANDARD_GALACTIC.put('t', "ℸ ̣");
        STANDARD_GALACTIC.put('u', "⚍");
        STANDARD_GALACTIC.put('v', "⍊");
        STANDARD_GALACTIC.put('w', "∴");
        STANDARD_GALACTIC.put('x', "̇/");
        STANDARD_GALACTIC.put('y', "׀׀");
        STANDARD_GALACTIC.put('z', "⨅");
        STANDARD_GALACTIC.put('.', "·-·");
    }

    private final Character[] MINECRAFT_COLOR_CHARS = new Character[]{
            '&',
            '§'
    };

    public String fromLatinToGalactic(String text) {
        return fromLatinToGalactic(text, false);
    }

    public String fromLatinToGalactic(String text, boolean ignoreMinecraftColorChar) {
        StringBuilder sb = new StringBuilder();
        char[] chars = text.toCharArray();

        for (int index = 0; index < chars.length; index++) {
            char character = chars[index];

            if (STANDARD_GALACTIC.containsKey(character)) {

                if (ignoreMinecraftColorChar && index > 0) {
                    char prevChar = text.charAt(index - 1);
                    boolean isColorChar = false;

                    for (char colorChar : MINECRAFT_COLOR_CHARS) {
                        if (colorChar == prevChar) {
                            isColorChar = true;
                            break;
                        }
                    }

                    if (isColorChar) {
                        continue;
                    }
                }

                sb.append(STANDARD_GALACTIC.get(character));
            }

        }

        return sb.toString();
    }
}
