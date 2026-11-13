package gg.saki.kiban.timer.command.custom;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.command.data.command.Command;
import gg.saki.kiban.timer.TimerModule;
import gg.saki.kiban.timer.custom.CustomTimer;
import gg.saki.kiban.util.TimeUtil;
import gg.saki.kiban.util.bukkit.ChatUtil;
import org.bukkit.command.CommandSender;

import java.util.Map;

/**
 * @author ROH0N
 */
public class CustomTimerListCommand {

    private static final String DIVIDER = "<blue><st>" + " ".repeat(79);

    @Command(names = {"customtimer list"}, permission = "kiban.command.customtimer.list")
    public static void execute(CommandSender sender) {

        ChatUtil.send(sender, DIVIDER);
        ChatUtil.send(sender, "<green>Custom Timers");

        for (Map.Entry<String, CustomTimer> entry : Kiban.getInstance().getModule(TimerModule.class).getAllCustomTimers().entrySet()) {
            ChatUtil.send(sender, "<gold>-> <yellow>" + ChatUtil.escape(entry.getKey()) + ": <red>" + TimeUtil.formatIntoDetailedString(entry.getValue().getRemaining()));
        }

        ChatUtil.send(sender, DIVIDER);
    }
}
