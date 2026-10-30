package gg.saki.kiban.menu.dialog.button;

import gg.saki.kiban.menu.dialog.DialogButton;
import gg.saki.kiban.menu.dialog.DialogMenu;
import gg.saki.kiban.menu.dialog.DialogResponse;
import org.bukkit.entity.Player;

public class DialogCloseButton extends DialogButton {

    private final String label;

    public DialogCloseButton() {
        this("<red>Close");
    }

    public DialogCloseButton(String label) {
        this.label = label;
    }

    @Override
    public String getLabel(Player player) {
        return this.label;
    }

    @Override
    public void onClick(Player player, DialogResponse response) {
        DialogMenu.close(player);
    }
}
