package gg.saki.kiban.command.bukkit;

import gg.saki.kiban.command.data.CommandMeta;
import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.help.HelpTopic;

import java.util.Set;

public class BukkitCommandTopic extends HelpTopic {

    private final CommandMeta meta;

    public BukkitCommandTopic(CommandMeta meta, Set<String> aliases) {
        this.meta = meta;
        this.name = "/" + this.meta.getName();

        String description = this.meta.getDescription();

        if (description.length() < 32) {
            this.shortText = description;
        } else {
            this.shortText = description.substring(0, 32);
        }

        StringBuilder stringBuilder = new StringBuilder();

        stringBuilder.append(ChatColor.GOLD);
        stringBuilder.append("Description: ");
        stringBuilder.append(ChatColor.WHITE);
        stringBuilder.append(this.meta.getDescription());
        stringBuilder.append("\n");
        stringBuilder.append(ChatColor.GOLD);
        stringBuilder.append("Usage: ");
        stringBuilder.append(ChatColor.WHITE);
        stringBuilder.append(this.meta.getUsageForHelpTopic());

        if (aliases != null && !aliases.isEmpty()) {
            stringBuilder.append("\n");
            stringBuilder.append(ChatColor.GOLD);
            stringBuilder.append("Aliases: ");
            stringBuilder.append(ChatColor.WHITE);
            stringBuilder.append(StringUtils.join(aliases, ", "));
        }

        this.amendedPermission = this.meta.getPermission();

        this.fullText = stringBuilder.toString();
    }

    @Override
    public boolean canSee(CommandSender commandSender) {
        return this.meta.hasPermission(commandSender);
    }

}
