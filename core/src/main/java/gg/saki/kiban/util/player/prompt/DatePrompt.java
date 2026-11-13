package gg.saki.kiban.util.player.prompt;

import org.bukkit.entity.Player;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.function.Consumer;

/**
 * @author ROH0N
 */
public class DatePrompt extends EzPrompt<Date> {

    public static final String PARSER_FORMAT = "dd-M-yyyy hh:mm:ss";
    public static final SimpleDateFormat DATE_FORMATTER = new SimpleDateFormat(PARSER_FORMAT);

    public DatePrompt(Consumer<Date> lambda) {
        super(lambda);
        this.setText("<green>Please input a date with this format: " + PARSER_FORMAT);
    }

    @Override
    public Date parse(Player player, String input) {
        try {
            return DATE_FORMATTER.parse(input);
        } catch (ParseException e) {
            return null;
        }
    }
}
