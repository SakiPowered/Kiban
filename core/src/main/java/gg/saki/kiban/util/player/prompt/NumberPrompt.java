package gg.saki.kiban.util.player.prompt;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.text.NumberFormat;
import java.text.ParseException;
import java.util.function.Consumer;
import java.util.regex.Pattern;

public class NumberPrompt extends EzPrompt<Number> {

    public static final Pattern NUMBER_REGEX = Pattern.compile("(-)?(^\\d{1,3}(,\\d{3})*)*(\\.?[0-9]*)?");

    public NumberPrompt(Consumer<Number> lambda) {
        super(lambda);
        this.setText(ChatColor.GREEN + "Please input a number.");
    }

    @Override
    public Number parse(Player player, String input) {

        if (!NUMBER_REGEX.matcher(input).matches()) {
            player.sendRawMessage(ChatColor.RED + "Your input doesn't match the expected regex: " + NUMBER_REGEX.pattern());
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
