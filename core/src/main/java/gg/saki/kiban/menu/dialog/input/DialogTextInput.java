package gg.saki.kiban.menu.dialog.input;

import com.github.retrooper.packetevents.protocol.dialog.input.InputControl;
import com.github.retrooper.packetevents.protocol.dialog.input.TextInputControl;
import gg.saki.kiban.menu.dialog.DialogInput;
import gg.saki.kiban.menu.dialog.DialogResponse;
import gg.saki.kiban.util.bukkit.ChatUtil;
import org.bukkit.entity.Player;

/**
 * @author ROH0N
 */
public abstract class DialogTextInput extends DialogInput<String> {

    protected DialogTextInput(String key) {
        super(key);
    }

    @Override
    public String getInitial(Player player) {
        return "";
    }

    public int getMaxLength(Player player) {
        return 32;
    }

    public int getMaxLines(Player player) {
        return 1;
    }

    @Override
    protected InputControl toControl(Player player, String value) {
        int limit = Math.max(1, this.getMaxLength(player));
        String start = value == null ? "" : value;

        if (start.length() > limit) {
            start = start.substring(0, limit);
        }

        int maxLines = this.getMaxLines(player);
        TextInputControl.MultilineOptions multiline = maxLines > 1 ? new TextInputControl.MultilineOptions(maxLines, null) : null;

        return new TextInputControl(this.clampWidth(this.getWidth(player)), ChatUtil.translate(this.getLabel(player)), true, start, limit, multiline);
    }

    @Override
    protected String read(DialogResponse response) {
        return response.getText(this.getKey());
    }
}
