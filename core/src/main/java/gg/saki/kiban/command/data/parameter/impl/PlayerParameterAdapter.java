package gg.saki.kiban.command.data.parameter.impl;

import gg.saki.kiban.util.bukkit.ChatUtil;
import gg.saki.kiban.command.data.parameter.ParameterAdapter;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author ROH0N
 */
public class PlayerParameterAdapter implements ParameterAdapter<Player> {

    @Getter @Setter private boolean allowHiddenPlayers = false;

    @Override
    public Player transform(CommandSender sender, String source) {

        if (sender instanceof Player && (source.equalsIgnoreCase(SELF_KEY_WORD) || source.isEmpty())) {
            return (Player) sender;
        }

        Player player = Bukkit.getServer().getPlayer(source);

        if (player == null || (sender instanceof Player && !((Player) sender).canSee(player) && !this.allowHiddenPlayers)) {
            ChatUtil.send(sender, "<red>No player with the name \"" + ChatUtil.escape(source) + "\" found.");
            return null;
        }

        return player;
    }

    @Override
    public boolean intercept(CommandSender sender, String value) {
        return !(sender instanceof Player) && (value.isEmpty() || value.equals(SELF_KEY_WORD));
    }

    @Override
    public List<String> tabComplete(Player player, Set<String> flags, String source) {
        return Bukkit.getServer().getOnlinePlayers().stream().filter(it -> {

            if (!flags.contains(IGNORE_HIDDEN_FLAG) && !player.canSee(it)) {
                return false;
            }

            return it.getName().regionMatches(true, 0, source, 0, source.length());
        }).map(Player::getName).collect(Collectors.toList());
    }


    public static final String SELF_KEY_WORD = "-0*self*0-";
    public static final String IGNORE_HIDDEN_FLAG = "IGNORE_HIDDEN";

}
