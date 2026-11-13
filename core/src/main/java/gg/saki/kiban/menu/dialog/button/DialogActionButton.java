package gg.saki.kiban.menu.dialog.button;

import gg.saki.kiban.menu.dialog.DialogButton;
import gg.saki.kiban.menu.dialog.DialogResponse;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * @author ROH0N
 */
public class DialogActionButton extends DialogButton {

    private final String label;
    private final BiConsumer<Player, DialogResponse> action;
    private final List<String> description;

    public DialogActionButton(String label, Consumer<Player> action, String... description) {
        this(label, (player, response) -> action.accept(player), description);
    }

    public DialogActionButton(String label, BiConsumer<Player, DialogResponse> action, String... description) {
        this.label = label;
        this.action = action;
        this.description = Arrays.asList(description);
    }

    @Override
    public String getLabel(Player player) {
        return this.label;
    }

    @Override
    public List<String> getTooltip(Player player) {
        return this.description;
    }

    @Override
    public void onClick(Player player, DialogResponse response) {
        this.action.accept(player, response);
    }
}
