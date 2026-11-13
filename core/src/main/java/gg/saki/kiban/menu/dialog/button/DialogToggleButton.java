package gg.saki.kiban.menu.dialog.button;

import gg.saki.kiban.menu.dialog.DialogButton;
import gg.saki.kiban.menu.dialog.DialogResponse;
import gg.saki.kiban.util.UnicodeUtil;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @author ROH0N
 */
public abstract class DialogToggleButton extends DialogButton {

    public abstract String getName(Player player);
    public abstract boolean isEnabled(Player player);
    public abstract void setEnabled(Player player, boolean enabled);

    public List<String> getDescription(Player player) {
        return Collections.emptyList();
    }

    @Override
    public String getLabel(Player player) {
        String mark = this.isEnabled(player) ? "<green>" + UnicodeUtil.CHECK_MARK : "<red>" + UnicodeUtil.CROSSED_MARK;
        return mark + " <white>" + this.getName(player);
    }

    @Override
    public List<String> getTooltip(Player player) {
        boolean enabled = this.isEnabled(player);
        List<String> tooltip = new ArrayList<>(this.getDescription(player));

        if (!tooltip.isEmpty()) {
            tooltip.add("");
        }

        tooltip.add("<gold>" + UnicodeUtil.THICK_VERTICAL_LINE + " <white>Status: " + (enabled ? "<green>Enabled" : "<red>Disabled"));
        tooltip.add("");
        tooltip.add("<yellow>Click to " + (enabled ? "disable" : "enable") + " this setting.");

        return tooltip;
    }

    @Override
    public void onClick(Player player, DialogResponse response) {
        this.setEnabled(player, !this.isEnabled(player));
    }

    @Override
    public boolean isRefresh(Player player) {
        return true;
    }
}
