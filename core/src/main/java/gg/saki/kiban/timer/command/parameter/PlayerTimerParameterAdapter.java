package gg.saki.kiban.timer.command.parameter;

import gg.saki.kiban.util.bukkit.ChatUtil;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.command.data.parameter.ParameterAdapter;
import gg.saki.kiban.timer.TimerModule;
import gg.saki.kiban.timer.TimerType;
import gg.saki.kiban.timer.player.PlayerTimerType;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author ROH0N
 */
public class PlayerTimerParameterAdapter implements ParameterAdapter<PlayerTimerType> {

    @Override
    public PlayerTimerType transform(CommandSender sender, String source) {

        TimerType type = Kiban.getInstance().getModule(TimerModule.class).getTimerTypeByName(source);

        if (!(type instanceof PlayerTimerType)) {
            ChatUtil.send(sender, "<red>Timer <yellow>" + ChatUtil.escape(source) + "<red> not found.");
            return null;
        }

        return (PlayerTimerType) type;
    }

    @Override
    public List<String> tabComplete(Player player, Set<String> flags, String source) {
        return Kiban.getInstance().getModule(TimerModule.class).getAllTimerTypes().stream()
                .filter(it -> it.getId().regionMatches(true, 0, source, 0, source.length()))
                .map(TimerType::getId)
                .collect(Collectors.toList());
    }
}
