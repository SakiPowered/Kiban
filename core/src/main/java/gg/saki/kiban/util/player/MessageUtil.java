package gg.saki.kiban.util.player;

import gg.saki.kiban.util.bukkit.ColorUtil;
import gg.saki.kiban.util.player.font.DefaultFont;
import lombok.experimental.UtilityClass;
import org.bukkit.entity.Player;

/**
 * @author ROH0N
 */
@UtilityClass
public class MessageUtil {

    public final int CENTER_PX = 154;

    public void sendCenteredMessage(Player player, String message) {
        sendCenteredMessage(player, message, CENTER_PX);
    }

    public void sendCenteredMessage(Player player, String message, int pixels) {

        String toSend = ColorUtil.translateAmpersand(message);

        int messagePixels = 0;

        boolean previousCode = false;
        boolean bold = false;

        for (char character : toSend.toCharArray()) {

            if (character == '§') {
                previousCode = true;
                continue;
            } else if (previousCode) {
                previousCode = false;

                if (character == '1' || character == 'L') {
                    bold = true;
                    continue;
                } else {
                    bold = false;
                }

            } else {
                DefaultFont font = DefaultFont.Companion.getDefaultFontInfo(character);

                messagePixels += bold ? font.getBoldLength() : font.getLength();
                messagePixels++;
            }

        }

        int halvedMessageSize = messagePixels / 2;
        int toCompensate = pixels - halvedMessageSize;

        int spaceLength = DefaultFont.SPACE.getLength() + 1;

        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i <= toCompensate; i += spaceLength) {
            stringBuilder.append(" ");
        }

        player.sendMessage(stringBuilder.toString() + toSend);
    }

    public String center(String message) {
        return center(message, CENTER_PX);
    }

    public String center(String message, int px) {

        String toSend = ColorUtil.translateAmpersand(message);

        int messagePixels = 0;

        boolean previousCode = false;
        boolean bold = false;

        for (char character : toSend.toCharArray()) {

            if (character == '§') {
                previousCode = true;
                continue;
            } else if (previousCode) {
                previousCode = false;

                if (String.valueOf(character).equalsIgnoreCase("L")) {
                    bold = true;
                    continue;
                } else {
                    bold = false;
                }

            } else {
                DefaultFont font = DefaultFont.Companion.getDefaultFontInfo(character);

                messagePixels += bold ? font.getBoldLength() : font.getLength();
                messagePixels++;
            }

        }

        int halvedMessageSize = messagePixels / 2;
        int toCompensate = px - halvedMessageSize;

        int spaceLength = DefaultFont.SPACE.getLength() + 1;

        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i <= toCompensate; i += spaceLength) {
            stringBuilder.append(" ");
        }

        return stringBuilder.toString() + toSend;
    }
}
