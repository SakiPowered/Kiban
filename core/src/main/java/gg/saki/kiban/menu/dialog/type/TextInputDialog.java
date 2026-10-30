package gg.saki.kiban.menu.dialog.type;

import gg.saki.kiban.menu.dialog.DialogButton;
import gg.saki.kiban.menu.dialog.DialogInput;
import gg.saki.kiban.menu.dialog.DialogMenu;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

public abstract class TextInputDialog extends DialogMenu {

    private static final String KEY = "text";

    public abstract String getLabel(Player player);

    public abstract void onConfirm(Player player, String text);

    public void onCancel(Player player) {
    }

    public String getInitial(Player player) {
        return "";
    }

    public int getMaxLength(Player player) {
        return 32;
    }

    public int getWidth(Player player) {
        return 300;
    }

    public int getMaxLines(Player player) {
        return 1;
    }

    @Override
    public List<DialogButton> getButtons(Player player) {
        return Collections.emptyList();
    }

    @Override
    public List<DialogInput> getInputs(Player player) {
        return List.of(DialogInput.text(KEY, this.getLabel(player), this.getInitial(player),
                this.getMaxLength(player), this.getWidth(player), this.getMaxLines(player)));
    }

    @Override
    public DialogButton getConfirmButton(Player player) {
        return DialogButton.of("<green>Confirm", (clicker, response) -> {
            String text = response.getText(KEY);
            text = text == null ? "" : text;

            int maxLength = Math.max(1, this.getMaxLength(clicker));
            if (text.length() > maxLength) {
                text = text.substring(0, maxLength);
            }

            this.onConfirm(clicker, text.trim());
        });
    }

    @Override
    public DialogButton getExitButton(Player player) {
        return DialogButton.of("<red>Cancel", this::onCancel);
    }
}
