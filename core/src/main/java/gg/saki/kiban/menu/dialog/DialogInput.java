package gg.saki.kiban.menu.dialog;

import com.github.retrooper.packetevents.protocol.dialog.input.Input;
import com.github.retrooper.packetevents.protocol.dialog.input.InputControl;
import lombok.Getter;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.regex.Pattern;

/**
 * @author ROH0N
 */
public abstract class DialogInput<T> {

    private static final Pattern KEY = Pattern.compile("[a-zA-Z0-9_]+");

    @Getter private final String key;

    protected DialogInput(String key) {
        if (key == null || !KEY.matcher(key).matches()) {
            throw new IllegalArgumentException("Dialog input key must match [a-zA-Z0-9_]+: " + key);
        }

        this.key = key;
    }

    public abstract String getLabel(Player player);
    public abstract T getInitial(Player player);

    public int getWidth(Player player) {
        return 200;
    }

    public void onChange(Player player, T value) {
    }

    public boolean isRefresh(Player player) {
        return false;
    }

    protected abstract InputControl toControl(Player player, T value);

    protected abstract T read(DialogResponse response);

    protected int clampWidth(int width) {
        return Math.max(1, Math.min(1024, width));
    }

    @SuppressWarnings("unchecked")
    T getValue(Player player, Map<String, Object> values) {
        Object stored = values.get(this.key);

        return stored != null ? (T) stored : this.getInitial(player);
    }

    Input toPacket(Player player, Map<String, Object> values) {
        return new Input(this.key, this.toControl(player, this.getValue(player, values)));
    }
}
