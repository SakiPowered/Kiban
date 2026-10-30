package gg.saki.kiban.util.player.prompt;

import org.bukkit.entity.Player;
import java.util.function.Consumer;

public class InputPrompt extends EzPrompt<String> {

    public InputPrompt(Consumer<String> lambda) {
        super(lambda);
    }

    @Override
    public String parse(Player player, String input) {
        return input;
    }
}
