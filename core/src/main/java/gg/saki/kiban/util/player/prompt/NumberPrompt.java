package gg.saki.kiban.util.player.prompt;

import gg.saki.kiban.util.bukkit.ChatUtil;
import org.bukkit.entity.Player;

import java.text.NumberFormat;
import java.text.ParseException;
import java.util.function.Consumer;
import java.util.regex.Pattern;

/**
 * @author ROH0N
 */
public class NumberPrompt extends EzPrompt<Number> {

    public static final Pattern NUMBER_REGEX = Pattern.compile("(-)?(^\\d{1,3}(,\\d{3})*)*(\\.?[0-9]*)?");

    public NumberPrompt(Consumer<Number> lambda) {
        super(lambda);
        this.setText("<green>Please input a number.");
    }

    @Override
    public Number parse(Player player, String input) {

        if (!NUMBER_REGEX.matcher(input).matches()) {
            ChatUtil.send(player, "<red>Your input doesn't match the expected regex: " + ChatUtil.escape(NUMBER_REGEX.pattern()));
            return null;
        }

        try {
            return NumberFormat.getInstance().parse(input
                    .replace(",", "")
                    .replace("_", "")
            );
        } catch (ParseException e) {
            return null;
        }
    }

}
