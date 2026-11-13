package gg.saki.kiban.menu.dialog.button;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.menu.MenuModule;
import gg.saki.kiban.menu.dialog.DialogButton;
import gg.saki.kiban.menu.dialog.DialogResponse;
import gg.saki.kiban.menu.dialog.OpenDialog;
import lombok.AllArgsConstructor;
import org.bukkit.entity.Player;

/**
 * @author ROH0N
 */
@AllArgsConstructor
public class DialogCloseButton extends DialogButton {

    private final String label;

    public DialogCloseButton() {
        this("<red>Close");
    }

    @Override
    public String getLabel(Player player) {
        return this.label;
    }

    @Override
    public void onClick(Player player, DialogResponse response) {
        OpenDialog open = Kiban.getInstance().getModule(MenuModule.class).getDialogById(player.getUniqueId());

        if (open != null) {
            open.getMenu().close(player);
        }
    }
}
