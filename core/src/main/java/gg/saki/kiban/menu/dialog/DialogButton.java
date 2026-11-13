package gg.saki.kiban.menu.dialog;

import com.github.retrooper.packetevents.protocol.dialog.action.DynamicCustomAction;
import com.github.retrooper.packetevents.protocol.dialog.button.ActionButton;
import com.github.retrooper.packetevents.protocol.dialog.button.CommonButtonData;
import com.github.retrooper.packetevents.resources.ResourceLocation;
import gg.saki.kiban.util.bukkit.ChatUtil;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

/**
 * @author ROH0N
 */
public abstract class DialogButton {

    public abstract String getLabel(Player player);

    public List<String> getTooltip(Player player) {
        return Collections.emptyList();
    }

    public int getWidth(Player player) {
        return 200;
    }

    public void onClick(Player player, DialogResponse response) {
    }

    public boolean isRefresh(Player player) {
        return false;
    }

    ActionButton toPacket(Player player, ResourceLocation id) {
        List<String> tooltip = this.getTooltip(player);

        return new ActionButton(
                new CommonButtonData(
                        ChatUtil.translate(this.getLabel(player)),
                        tooltip == null || tooltip.isEmpty() ? null : ChatUtil.translate(String.join("\n", tooltip)),
                        Math.max(1, Math.min(1024, this.getWidth(player)))),
                new DynamicCustomAction(id, null));
    }
}
