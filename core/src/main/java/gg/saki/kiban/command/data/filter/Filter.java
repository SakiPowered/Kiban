package gg.saki.kiban.command.data.filter;

import org.bukkit.command.CommandSender;

public abstract class Filter {

    public abstract boolean filters(CommandSender sender, String message);
}
