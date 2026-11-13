package gg.saki.kiban.menu.dialog.button;

import gg.saki.kiban.menu.dialog.DialogButton;
import gg.saki.kiban.menu.dialog.DialogResponse;
import gg.saki.kiban.util.UnicodeUtil;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @author ROH0N
 */
public abstract class DialogCycleButton<T> extends DialogButton {

    public abstract String getName(Player player);
    public abstract List<T> getOptions(Player player);
    public abstract T getSelected(Player player);
    public abstract void setSelected(Player player, T option);

    public String getDisplay(T option) {
        return String.valueOf(option);
    }

    public List<String> getDescription(Player player) {
        return Collections.emptyList();
    }

    @Override
    public String getLabel(Player player) {
        return "<gold>" + UnicodeUtil.SWAP_ARROWS + " <white>" + this.getName(player) + ": <yellow>" + this.getDisplay(this.getSelected(player));
    }

    @Override
    public List<String> getTooltip(Player player) {
        T selected = this.getSelected(player);
        List<String> tooltip = new ArrayList<>(this.getDescription(player));

        if (!tooltip.isEmpty()) {
            tooltip.add("");
        }

        for (T option : this.getOptions(player)) {
            tooltip.add(Objects.equals(option, selected)
                    ? "<green>" + UnicodeUtil.DOUBLE_ARROW_RIGHT + " " + this.getDisplay(option)
                    : "<dark_gray>" + UnicodeUtil.DOUBLE_ARROW_RIGHT + " <gray>" + this.getDisplay(option));
        }

        tooltip.add("");
        tooltip.add("<yellow>Click to cycle.");

        return tooltip;
    }

    @Override
    public void onClick(Player player, DialogResponse response) {
        List<T> options = this.getOptions(player);

        if (options.isEmpty()) {
            return;
        }

        int index = options.indexOf(this.getSelected(player));
        this.setSelected(player, options.get((index + 1) % options.size()));
    }

    @Override
    public boolean isRefresh(Player player) {
        return true;
    }
}
