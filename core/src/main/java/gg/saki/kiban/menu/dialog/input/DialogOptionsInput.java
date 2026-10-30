package gg.saki.kiban.menu.dialog.input;

import com.github.retrooper.packetevents.protocol.dialog.input.InputControl;
import com.github.retrooper.packetevents.protocol.dialog.input.SingleOptionInputControl;
import gg.saki.kiban.menu.dialog.DialogInput;
import gg.saki.kiban.menu.dialog.DialogResponse;
import gg.saki.kiban.util.bukkit.ChatUtil;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public abstract class DialogOptionsInput extends DialogInput<String> {

    protected DialogOptionsInput(String key) {
        super(key);
    }

    /**
     * @return option ids mapped to their display labels, in display order (use a LinkedHashMap)
     */
    public abstract Map<String, String> getOptions(Player player);

    @Override
    public String getInitial(Player player) {
        return null;
    }

    @Override
    protected InputControl toControl(Player player, String value) {
        Map<String, String> options = this.getOptions(player);
        String selected = value != null && options.containsKey(value) ? value : null;

        List<SingleOptionInputControl.Entry> entries = new ArrayList<>(options.size());

        for (Map.Entry<String, String> option : options.entrySet()) {
            boolean initial = selected == null ? entries.isEmpty() : option.getKey().equals(selected);
            entries.add(new SingleOptionInputControl.Entry(option.getKey(), ChatUtil.translate(option.getValue()), initial));
        }

        return new SingleOptionInputControl(clampWidth(this.getWidth(player)), entries, ChatUtil.translate(this.getLabel(player)), true);
    }

    @Override
    protected String read(DialogResponse response) {
        return response.getText(this.getKey());
    }
}
