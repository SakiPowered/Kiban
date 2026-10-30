package gg.saki.kiban.menu.dialog;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Getter
@RequiredArgsConstructor
public final class OpenDialog {

    private final DialogMenu menu;
    private final int session;
    private final List<DialogButton> buttons;
    private final DialogButton exitButton;
    private final DialogButton confirmButton;
    private final List<DialogInput<?>> inputs;

    // last known input values, kept so refreshing the dialog doesn't reset what the player entered
    private final Map<String, Object> values;

    /**
     * Reads the submitted input values, firing {@link DialogInput#onChange} for each one that changed.
     *
     * @return whether a changed input requested a refresh
     */
    public boolean applyInputs(Player player, DialogResponse response) {
        boolean refresh = false;

        for (DialogInput<?> input : this.inputs) {
            refresh |= this.apply(player, input, response);
        }

        return refresh;
    }

    private <T> boolean apply(Player player, DialogInput<T> input, DialogResponse response) {
        T value = input.read(response);

        if (value == null || Objects.equals(value, input.getValue(player, this.values))) {
            return false;
        }

        this.values.put(input.getKey(), value);
        input.onChange(player, value);

        return input.isRefresh(player);
    }
}
