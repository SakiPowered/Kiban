package gg.saki.kiban.menu.dialog;

import com.github.retrooper.packetevents.protocol.dialog.input.BooleanInputControl;
import com.github.retrooper.packetevents.protocol.dialog.input.Input;
import com.github.retrooper.packetevents.protocol.dialog.input.NumberRangeInputControl;
import com.github.retrooper.packetevents.protocol.dialog.input.SingleOptionInputControl;
import com.github.retrooper.packetevents.protocol.dialog.input.TextInputControl;
import gg.saki.kiban.util.bukkit.ChatUtil;
import lombok.AccessLevel;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public final class DialogInput {

    private static final int DEFAULT_WIDTH = 200;

    private static final Pattern KEY = Pattern.compile("[a-zA-Z0-9_]+");

    @Getter(AccessLevel.PACKAGE)
    private final Input handle;

    private DialogInput(String key, com.github.retrooper.packetevents.protocol.dialog.input.InputControl control) {
        if (!KEY.matcher(key).matches()) {
            throw new IllegalArgumentException("Dialog input key must match [a-zA-Z0-9_]+: " + key);
        }

        this.handle = new Input(key, control);
    }

    public static DialogInput text(String key, String label) {
        return text(key, label, "", 32);
    }

    public static DialogInput text(String key, String label, String initial, int maxLength) {
        return text(key, label, initial, maxLength, DEFAULT_WIDTH, 1);
    }

    public static DialogInput text(String key, String label, String initial, int maxLength, int width, int maxLines) {
        int limit = Math.max(1, maxLength);
        String start = initial == null ? "" : initial;

        if (start.length() > limit) {
            start = start.substring(0, limit);
        }

        TextInputControl.MultilineOptions multiline = maxLines > 1 ? new TextInputControl.MultilineOptions(maxLines, null) : null;

        return new DialogInput(key, new TextInputControl(Math.max(1, Math.min(1024, width)), ChatUtil.translate(label), true, start, limit, multiline));
    }

    public static DialogInput toggle(String key, String label, boolean initial) {
        return new DialogInput(key, new BooleanInputControl(ChatUtil.translate(label), initial, "true", "false"));
    }

    public static DialogInput slider(String key, String label, float min, float max, float step, float initial) {
        return new DialogInput(key, new NumberRangeInputControl(DEFAULT_WIDTH, ChatUtil.translate(label), "options.generic_value",
                new NumberRangeInputControl.RangeInfo(min, max, initial, step)));
    }

    public static DialogInput options(String key, String label, Map<String, String> options) {
        List<SingleOptionInputControl.Entry> entries = new ArrayList<>(options.size());

        for (Map.Entry<String, String> option : options.entrySet()) {
            entries.add(new SingleOptionInputControl.Entry(option.getKey(), ChatUtil.translate(option.getValue()), entries.isEmpty()));
        }

        return new DialogInput(key, new SingleOptionInputControl(DEFAULT_WIDTH, entries, ChatUtil.translate(label), true));
    }
}
