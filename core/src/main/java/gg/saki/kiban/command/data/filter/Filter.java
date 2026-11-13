package gg.saki.kiban.command.data.filter;

import org.bukkit.command.CommandSender;

/**
 * @author ROH0N
 */
public abstract class Filter {

    public abstract boolean filters(CommandSender sender, String message);
}
