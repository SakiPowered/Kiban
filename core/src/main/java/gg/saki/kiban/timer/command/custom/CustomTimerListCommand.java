package gg.saki.kiban.timer.command.custom;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.command.data.command.Command;
import gg.saki.kiban.timer.TimerModule;
import gg.saki.kiban.timer.custom.CustomTimer;
import gg.saki.kiban.util.TimeUtil;
import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

import java.util.Map;

public class CustomTimerListCommand {

    @Command(names = {"customtimer list"}, permission = "kiban.command.customtimer.list")
    public static void execute(CommandSender sender) {

        sender.sendMessage(ChatColor.BLUE.toString() + ChatColor.STRIKETHROUGH + StringUtils.repeat(" ", 79));
        sender.sendMessage(ChatColor.GREEN + "Custom Timers");

        for (Map.Entry<String, CustomTimer> entry : Kiban.getInstance().getModule(TimerModule.class).getAllCustomTimers().entrySet()) {
            sender.sendMessage(ChatColor.GOLD + "-> " + ChatColor.YELLOW + entry.getKey() + ": " + ChatColor.RED + TimeUtil.formatIntoDetailedString(entry.getValue().getRemaining()));
        }

        sender.sendMessage(ChatColor.BLUE.toString() + ChatColor.STRIKETHROUGH + StringUtils.repeat(" ", 79));
    }
}
