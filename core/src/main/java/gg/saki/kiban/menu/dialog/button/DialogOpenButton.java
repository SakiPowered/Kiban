package gg.saki.kiban.menu.dialog.button;

import gg.saki.kiban.menu.Menu;
import gg.saki.kiban.menu.dialog.DialogButton;
import gg.saki.kiban.menu.dialog.DialogMenu;
import gg.saki.kiban.menu.dialog.DialogResponse;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * @author ROH0N
 */
public class DialogOpenButton extends DialogButton {

    private final String label;
    private final DialogMenu menu;
    private final Consumer<Player> opener;
    private final List<String> description;

    public DialogOpenButton(String label, DialogMenu menu, String... description) {
        this(label, menu, menu::open, description);
    }

    public DialogOpenButton(String label, Menu menu, String... description) {
        this(label, null, menu::open, description);
    }

    private DialogOpenButton(String label, DialogMenu menu, Consumer<Player> opener, String... description) {
        this.label = label;
        this.menu = menu;
        this.opener = opener;
        this.description = Arrays.asList(description);
    }

    @Override
    public String getLabel(Player player) {
        return this.label;
    }

    @Override
    public List<String> getTooltip(Player player) {
        List<String> tooltip = new ArrayList<>(this.description);
        List<String> preview = this.getPreview(player);

        if (!preview.isEmpty()) {
            if (!tooltip.isEmpty()) {
                tooltip.add("");
            }

            tooltip.addAll(preview);
        }

        if (!tooltip.isEmpty()) {
            tooltip.add("");
        }

        tooltip.add("<yellow>Click to open.");

        return tooltip;
    }

    public List<String> getPreview(Player player) {
        if (this.menu == null) {
            return Collections.emptyList();
        }

        return this.menu.getButtons(player).stream().map(button -> button.getLabel(player)).toList();
    }

    @Override
    public void onClick(Player player, DialogResponse response) {
        this.opener.accept(player);
    }
}
