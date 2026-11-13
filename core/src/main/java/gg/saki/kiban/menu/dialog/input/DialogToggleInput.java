package gg.saki.kiban.menu.dialog.input;

import com.github.retrooper.packetevents.protocol.dialog.input.BooleanInputControl;
import com.github.retrooper.packetevents.protocol.dialog.input.InputControl;
import gg.saki.kiban.menu.dialog.DialogInput;
import gg.saki.kiban.menu.dialog.DialogResponse;
import gg.saki.kiban.util.bukkit.ChatUtil;
import org.bukkit.entity.Player;

/**
 * @author ROH0N
 */
public abstract class DialogToggleInput extends DialogInput<Boolean> {

    protected DialogToggleInput(String key) {
        super(key);
    }

    @Override
    public Boolean getInitial(Player player) {
        return false;
    }

    @Override
    protected InputControl toControl(Player player, Boolean value) {
        return new BooleanInputControl(ChatUtil.translate(this.getLabel(player)), Boolean.TRUE.equals(value), "true", "false");
    }

    @Override
    protected Boolean read(DialogResponse response) {
        return response.has(this.getKey()) ? response.getBoolean(this.getKey()) : null;
    }
}
