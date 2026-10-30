package gg.saki.kiban.menu.dialog;

import com.github.retrooper.packetevents.protocol.dialog.CommonDialogData;
import com.github.retrooper.packetevents.protocol.dialog.ConfirmationDialog;
import com.github.retrooper.packetevents.protocol.dialog.Dialog;
import com.github.retrooper.packetevents.protocol.dialog.DialogAction;
import com.github.retrooper.packetevents.protocol.dialog.MultiActionDialog;
import com.github.retrooper.packetevents.protocol.dialog.NoticeDialog;
import com.github.retrooper.packetevents.protocol.dialog.body.DialogBody;
import com.github.retrooper.packetevents.protocol.dialog.body.PlainMessage;
import com.github.retrooper.packetevents.protocol.dialog.body.PlainMessageDialogBody;
import com.github.retrooper.packetevents.protocol.dialog.button.ActionButton;
import com.github.retrooper.packetevents.resources.ResourceLocation;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerClearDialog;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerShowDialog;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.menu.MenuModule;
import gg.saki.kiban.menu.dialog.button.DialogCloseButton;
import gg.saki.kiban.util.bukkit.ChatUtil;
import gg.saki.kiban.util.bukkit.Packets;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public abstract class DialogMenu {

    public static final String NAMESPACE = "kiban";

    private static final AtomicInteger SESSIONS = new AtomicInteger();

    private static final DialogButton CLOSE_BUTTON = new DialogCloseButton();

    private static final int BODY_WIDTH = 400;

    public abstract String getTitle(Player player);
    public abstract List<DialogButton> getButtons(Player player);

    public List<String> getBody(Player player) {
        return Collections.emptyList();
    }

    public List<DialogInput<?>> getInputs(Player player) {
        return Collections.emptyList();
    }

    public DialogButton getExitButton(Player player) {
        return CLOSE_BUTTON;
    }

    public DialogButton getConfirmButton(Player player) {
        return null;
    }

    public int getColumns(Player player) {
        return 2;
    }

    public boolean isCloseWithEscape(Player player) {
        return true;
    }

    public void onClose(Player player) {}

    public void open(Player player) {
        if (player.getOpenInventory().getType() != InventoryType.CRAFTING) {
            player.closeInventory();
        }

        this.show(player, new HashMap<>());
    }

    /**
     * Re-renders the dialog if it is open, keeping the values the player has entered into its inputs.
     */
    public void update(Player player) {
        OpenDialog open = module().getDialogById(player.getUniqueId());

        if (open != null && open.getMenu() == this) {
            this.show(player, open.getValues());
        }
    }

    public boolean isOpen(Player player) {
        OpenDialog open = module().getDialogById(player.getUniqueId());
        return open != null && open.getMenu() == this;
    }

    public static void close(Player player) {
        OpenDialog open = module().removeDialog(player.getUniqueId());
        if (open == null) {
            return;
        }

        Packets.send(player, new WrapperPlayServerClearDialog());
        open.getMenu().onClose(player);
    }

    private void show(Player player, Map<String, Object> values) {
        int session = SESSIONS.incrementAndGet();

        List<DialogButton> buttons = new ArrayList<>(this.getButtons(player));
        DialogButton exit = this.getExitButton(player);
        DialogButton confirm = this.getConfirmButton(player);
        List<DialogInput<?>> inputs = List.copyOf(this.getInputs(player));

        if (buttons.isEmpty() && confirm == null && exit == null) {
            exit = CLOSE_BUTTON;
        }

        List<ActionButton> actions = new ArrayList<>(buttons.size());
        for (int i = 0; i < buttons.size(); i++) {
            actions.add(buttons.get(i).toPacket(player, id(session, String.valueOf(i))));
        }

        ActionButton exitAction = exit == null ? null : exit.toPacket(player, id(session, "exit"));
        ActionButton confirmAction = confirm == null ? null : confirm.toPacket(player, id(session, "confirm"));

        CommonDialogData common = new CommonDialogData(
                ChatUtil.translate(this.getTitle(player)),
                null,
                this.isCloseWithEscape(player),
                false,
                DialogAction.NONE,
                this.toBody(this.getBody(player)),
                inputs.stream().map(input -> input.toPacket(player, values)).toList());

        Dialog dialog;

        if (confirmAction != null && exitAction != null && actions.isEmpty()) {
            dialog = new ConfirmationDialog(common, confirmAction, exitAction);
        } else {
            if (confirmAction != null) {
                actions.add(confirmAction);
            }

            dialog = actions.isEmpty()
                    ? new NoticeDialog(common, exitAction)
                    : new MultiActionDialog(common, actions, exitAction, Math.max(1, this.getColumns(player)));
        }

        module().setDialog(player.getUniqueId(), new OpenDialog(this, session, buttons, exit, confirm, inputs, values));
        Packets.send(player, new WrapperPlayServerShowDialog(dialog));
    }

    private List<DialogBody> toBody(List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            return Collections.emptyList();
        }

        return List.of(new PlainMessageDialogBody(new PlainMessage(ChatUtil.translate(String.join("\n", lines)), BODY_WIDTH)));
    }

    private static ResourceLocation id(int session, String button) {
        return new ResourceLocation(NAMESPACE, "dialog/" + session + "/" + button);
    }

    private static MenuModule module() {
        return Kiban.getInstance().getModule(MenuModule.class);
    }
}
