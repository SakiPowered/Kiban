package gg.saki.kiban.util.player.prompt;

import gg.saki.kiban.util.TimeUtil;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import java.util.function.Consumer;

public class DurationPrompt extends EzPrompt<Long> {

    public DurationPrompt(Consumer<Long> lambda) {
        super(lambda);
        this.setText(ChatColor.GREEN + "Please input a duration.");
    }

    @Override
    public Long parse(Player player, String input) {
        return TimeUtil.parseTime(input);
    }

}
