package gg.saki.kiban.menu.dialog.input;

import com.github.retrooper.packetevents.protocol.dialog.input.InputControl;
import com.github.retrooper.packetevents.protocol.dialog.input.NumberRangeInputControl;
import gg.saki.kiban.menu.dialog.DialogInput;
import gg.saki.kiban.menu.dialog.DialogResponse;
import gg.saki.kiban.util.bukkit.ChatUtil;
import org.bukkit.entity.Player;

public abstract class DialogSliderInput extends DialogInput<Float> {

    protected DialogSliderInput(String key) {
        super(key);
    }

    public abstract float getMin(Player player);
    public abstract float getMax(Player player);

    public float getStep(Player player) {
        return 1;
    }

    /**
     * Translation key used to render the label, receives the label and the current value as arguments.
     */
    public String getFormat(Player player) {
        return "options.generic_value";
    }

    @Override
    public Float getInitial(Player player) {
        return this.getMin(player);
    }

    @Override
    protected InputControl toControl(Player player, Float value) {
        float min = this.getMin(player);
        float max = this.getMax(player);
        float start = value == null ? min : Math.max(min, Math.min(max, value));

        return new NumberRangeInputControl(clampWidth(this.getWidth(player)), ChatUtil.translate(this.getLabel(player)), this.getFormat(player),
                new NumberRangeInputControl.RangeInfo(min, max, start, this.getStep(player)));
    }

    @Override
    protected Float read(DialogResponse response) {
        return response.has(this.getKey()) ? response.getNumber(this.getKey()) : null;
    }
}
