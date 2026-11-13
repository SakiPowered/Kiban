package gg.saki.kiban.command.data.parameter.impl;

import gg.saki.kiban.util.TimeUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import gg.saki.kiban.command.data.parameter.ParameterAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * @author ROH0N
 */
public class LongParameterAdapter implements ParameterAdapter<Long> {

    @Override
    public Long transform(CommandSender sender, String source) {

        if (source.regionMatches(true, 0, "perm", 0, 4)) {
            return 0L;
        }

        try {
            return TimeUtil.parseTime(source);
        } catch (NumberFormatException e) {
            return 0L;
        }

    }

    @Override
    public List<String> tabComplete(Player player, Set<String> flags, String source) {
        return new ArrayList<>();
    }
}
