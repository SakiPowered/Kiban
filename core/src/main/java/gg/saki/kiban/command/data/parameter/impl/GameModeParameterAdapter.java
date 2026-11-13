package gg.saki.kiban.command.data.parameter.impl;

import gg.saki.kiban.util.bukkit.ChatUtil;
import gg.saki.kiban.command.data.parameter.ParameterAdapter;
import org.bukkit.GameMode;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author ROH0N
 */
public class GameModeParameterAdapter implements ParameterAdapter<GameMode> {

    public static final String TOGGLE_KEY_WORD = "-0*toggle*0-";

    private final Map<String, GameMode> gameModes = new HashMap<>();

    public GameModeParameterAdapter() {
        this.gameModes.put("s", GameMode.SURVIVAL);
        this.gameModes.put("c", GameMode.CREATIVE);
        this.gameModes.put("a", GameMode.ADVENTURE);
        this.gameModes.put("spec", GameMode.SPECTATOR);

        for (GameMode it : GameMode.values()) {
            this.gameModes.put(String.valueOf(it.getValue()), it);
            this.gameModes.put(it.name().toLowerCase(), it);
        }
    }

    @Override
    public GameMode transform(CommandSender sender, String source) {
        if (sender instanceof Player && source.equalsIgnoreCase(TOGGLE_KEY_WORD)) {
            Player player = (Player) sender;

            if (player.getGameMode() == GameMode.CREATIVE) {
                return GameMode.SURVIVAL;
            }

            return GameMode.CREATIVE;
        }

        GameMode gameMode = this.gameModes.get(source.toLowerCase());

        if (gameMode == null) {
            ChatUtil.send(sender, "<red>No gamemode with the name \"" + ChatUtil.escape(source) + "\" found.");
            return null;
        }

        return gameMode;
    }

    @Override
    public List<String> tabComplete(Player player, Set<String> flags, String source) {
        return this.gameModes.keySet().stream()
                .filter(it -> it.toLowerCase().startsWith(source.toLowerCase()))
                .collect(Collectors.toList());
    }

}
