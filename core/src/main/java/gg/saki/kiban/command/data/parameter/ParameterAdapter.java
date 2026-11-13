package gg.saki.kiban.command.data.parameter;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Set;

/**
 * @author ROH0N
 */
public interface ParameterAdapter<T> {

    T transform(CommandSender sender, String source);
    List<String> tabComplete(Player player, Set<String> flags, String source);

    default boolean ensureAsync() {
        return false;
    }

    default boolean intercept(CommandSender sender, String value) {
        return false;
    }
}
