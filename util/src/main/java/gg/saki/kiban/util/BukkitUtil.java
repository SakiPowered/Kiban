package gg.saki.kiban.util;

import lombok.experimental.UtilityClass;

@UtilityClass
public final class BukkitUtil {

    private final char COLOR_CHAR = '\u00A7';

    public String translateColorCodes(String text) {
        return translateColorCodes('&', text);
    }

    public String translateColorCodes(char altColorChar, String text) {
        char[] b = text.toCharArray();

        for (int i = 0; i < b.length - 1; i++) {

            if (b[i] == altColorChar && "0123456789AaBbCcDdEeFfKkLlMmNnOoRr".indexOf(b[i + 1]) > -1) {
                b[i] = COLOR_CHAR;
                b[i + 1] = Character.toLowerCase(b[i + 1]);
            }

        }

        return new String(b);
    }

}
