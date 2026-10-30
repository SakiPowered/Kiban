package gg.saki.kiban.timer.command.custom;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.command.data.command.Command;
import gg.saki.kiban.command.data.parameter.Parameter;
import gg.saki.kiban.timer.TimerModule;
import gg.saki.kiban.timer.custom.CustomTimer;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

public class CustomTimerDeleteCommand {

    @Command(names = {"customtimer delete"}, permission = "kiban.command.customtimer.delete")
    public static void execute(CommandSender sender, @Parameter(name = "name") String name) {

        CustomTimer timer = Kiban.getInstance().getModule(TimerModule.class).removeCustomTimer(name);

        if (timer == null) {
            sender.sendMessage(ChatColor.RED + "No custom time with the name \"" + name + "\" found.");
            return;
        }

        sender.sendMessage(ChatColor.RED + "Removed custom timer " + timer.getText() + ChatColor.RED + ".");
    }
}
