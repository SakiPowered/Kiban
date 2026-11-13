package gg.saki.kiban.timer.command.custom;

import gg.saki.kiban.util.bukkit.ChatUtil;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.command.data.command.Command;
import gg.saki.kiban.command.data.parameter.Parameter;
import gg.saki.kiban.timer.TimerModule;
import gg.saki.kiban.timer.custom.CustomTimer;
import org.bukkit.command.CommandSender;

/**
 * @author ROH0N
 */
public class CustomTimerDeleteCommand {

    @Command(names = {"customtimer delete"}, permission = "kiban.command.customtimer.delete")
    public static void execute(CommandSender sender, @Parameter(name = "name") String name) {

        CustomTimer timer = Kiban.getInstance().getModule(TimerModule.class).removeCustomTimer(name);

        if (timer == null) {
            ChatUtil.send(sender, "<red>No custom time with the name \"" + ChatUtil.escape(name) + "\" found.");
            return;
        }

        ChatUtil.send(sender, "<red>Removed custom timer " + timer.getText() + "<red>.");
    }
}
