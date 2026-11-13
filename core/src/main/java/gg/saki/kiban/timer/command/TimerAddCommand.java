package gg.saki.kiban.timer.command;

import gg.saki.kiban.util.bukkit.ChatUtil;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.command.data.command.Command;
import gg.saki.kiban.command.data.parameter.Parameter;
import gg.saki.kiban.command.data.parameter.impl.PlayerParameterAdapter;
import gg.saki.kiban.timer.TimerModule;
import gg.saki.kiban.timer.player.PlayerTimerType;
import gg.saki.kiban.util.TimeUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * @author ROH0N
 */
public class TimerAddCommand {

    public static final String PERMISSION = "kiban.command.timer.add";

    @Command(names = {"timer add", "timer set"}, permission = PERMISSION)
    public static void execute(CommandSender sender,
                               @Parameter(name = "timer") PlayerTimerType type,
                               @Parameter(name = "duration") long duration,
                               @Parameter(name = "player", defaultValue = PlayerParameterAdapter.SELF_KEY_WORD) Player target
    ) {

        if (sender instanceof Player && !((Player) sender).getUniqueId().equals(target.getUniqueId()) && !sender.hasPermission(PERMISSION + ".other")) {
            ChatUtil.send(sender, "<red>You cannot add timers to other players.");
            return;
        }

        Kiban.getInstance().getModule(TimerModule.class).addTimer(target, type, duration, false);

        if (!(sender instanceof Player) || !((Player) sender).getUniqueId().equals(target.getUniqueId())) {
            ChatUtil.send(sender, "<yellow>Added " + ChatUtil.escape(type.getId()) + "<yellow> to " + ChatUtil.escape(target.getName()) + "<yellow> for <red>" + TimeUtil.formatIntoDetailedString(duration) + "<yellow>.");
            return;
        }

        ChatUtil.send(sender, "<yellow>You have been put on " + ChatUtil.escape(type.getId()) + "<yellow> for <red>" + TimeUtil.formatIntoDetailedString(duration) + "<yellow>.");
    }
}
