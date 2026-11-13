package gg.saki.kiban.timer.command;

import gg.saki.kiban.util.bukkit.ChatUtil;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.command.data.command.Command;
import gg.saki.kiban.command.data.parameter.Parameter;
import gg.saki.kiban.command.data.parameter.impl.PlayerParameterAdapter;
import gg.saki.kiban.timer.TimerModule;
import gg.saki.kiban.timer.player.PlayerTimerType;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * @author ROH0N
 */
public class TimerRemoveCommand {

    public static final String PERMISSION = "kiban.command.timer.remove";

    @Command(names = {"timer remove"}, permission = PERMISSION)
    public static void execute(CommandSender sender,
                               @Parameter(name = "timer") PlayerTimerType type,
                               @Parameter(name = "player", defaultValue = PlayerParameterAdapter.SELF_KEY_WORD) Player target
    ) {

        if (sender instanceof Player && !((Player) sender).getUniqueId().equals(target.getUniqueId()) && !sender.hasPermission(PERMISSION + ".other")) {
            ChatUtil.send(sender, "<red>You cannot remove timers from other players.");
            return;
        }

        Kiban.getInstance().getModule(TimerModule.class).removeTimer(target, type);

        if (!(sender instanceof Player) || !((Player) sender).getUniqueId().equals(target.getUniqueId())) {
            ChatUtil.send(sender, "<yellow>Removed " + ChatUtil.escape(type.getId()) + "<yellow> for " + ChatUtil.escape(target.getName()) + "<yellow>.");
            return;
        }

        ChatUtil.send(sender, "<yellow>Removed your " + ChatUtil.escape(type.getId()) + "<yellow> timer.");
    }
}
