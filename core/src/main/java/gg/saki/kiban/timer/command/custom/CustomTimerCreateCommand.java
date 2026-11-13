package gg.saki.kiban.timer.command.custom;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.command.data.command.Command;
import gg.saki.kiban.command.data.parameter.Parameter;
import gg.saki.kiban.timer.TimerModule;
import gg.saki.kiban.timer.custom.CustomTimer;
import gg.saki.kiban.util.TimeUtil;
import gg.saki.kiban.util.bukkit.ChatUtil;
import org.bukkit.command.CommandSender;

/**
 * @author ROH0N
 */
public class CustomTimerCreateCommand {

    @Command(names = {"customtimer create"}, permission = "kiban.command.customtimer.create")
    public static void execute(CommandSender sender,
                               @Parameter(name = "name") String name,
                               @Parameter(name = "duration") long duration,
                               @Parameter(name = "text", wildcard = true) String text
    ) {

        CustomTimer timer = new CustomTimer(duration, name, text, true);

        Kiban.getInstance().getModule(TimerModule.class).addCustomTimer(name, timer);

        ChatUtil.send(sender, "<gold>Created new custom timer " + text + "<gold> for <blue>" + TimeUtil.formatIntoDetailedString(duration) + "<gold>.");
    }
}
