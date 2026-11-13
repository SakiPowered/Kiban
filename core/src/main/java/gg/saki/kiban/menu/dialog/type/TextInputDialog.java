package gg.saki.kiban.menu.dialog.type;

import gg.saki.kiban.menu.dialog.DialogButton;
import gg.saki.kiban.menu.dialog.DialogInput;
import gg.saki.kiban.menu.dialog.DialogMenu;
import gg.saki.kiban.menu.dialog.button.DialogActionButton;
import gg.saki.kiban.menu.dialog.input.DialogTextInput;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

/**
 * @author ROH0N
 */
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
    public List<DialogInput<?>> getInputs(Player player) {
        return List.of(new DialogTextInput(KEY) {
            @Override
            public String getLabel(Player player) {
                return TextInputDialog.this.getLabel(player);
            }

            @Override
            public String getInitial(Player player) {
                return TextInputDialog.this.getInitial(player);
            }

            @Override
            public int getMaxLength(Player player) {
                return TextInputDialog.this.getMaxLength(player);
            }

            @Override
            public int getWidth(Player player) {
                return TextInputDialog.this.getWidth(player);
            }

            @Override
            public int getMaxLines(Player player) {
                return TextInputDialog.this.getMaxLines(player);
            }
        });
    }

    @Override
    public DialogButton getConfirmButton(Player player) {
        return new DialogActionButton("<green>Confirm", (clicker, response) -> {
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
        return new DialogActionButton("<red>Cancel", this::onCancel);
    }
}
