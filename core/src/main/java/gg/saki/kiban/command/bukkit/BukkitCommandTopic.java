package gg.saki.kiban.command.bukkit;

import gg.saki.kiban.command.data.CommandMeta;
import gg.saki.kiban.util.bukkit.ChatUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.help.HelpTopic;

import java.util.Set;

/**
 * @author ROH0N
 */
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

        String text = "<gold>Description: <white>" + ChatUtil.escape(description)
                + "<newline><gold>Usage: <white>" + ChatUtil.escape(this.meta.getUsageForHelpTopic());

        if (aliases != null && !aliases.isEmpty()) {
            text += "<newline><gold>Aliases: <white>" + ChatUtil.escape(String.join(", ", aliases));
        }

        this.amendedPermission = this.meta.getPermission();

        this.fullText = ChatUtil.legacy(text);
    }

    @Override
    public boolean canSee(CommandSender commandSender) {
        return this.meta.hasPermission(commandSender);
    }

}
