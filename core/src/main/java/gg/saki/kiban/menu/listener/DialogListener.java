package gg.saki.kiban.menu.listener;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.resources.ResourceLocation;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientCustomClickAction;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.menu.MenuModule;
import gg.saki.kiban.menu.dialog.DialogButton;
import gg.saki.kiban.menu.dialog.DialogMenu;
import gg.saki.kiban.menu.dialog.DialogResponse;
import gg.saki.kiban.menu.dialog.OpenDialog;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * @author ROH0N
 */
public class DialogListener extends PacketListenerAbstract implements Listener {

    public DialogListener() {
        super(PacketListenerPriority.NORMAL);
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (event.getPacketType() != PacketType.Play.Client.CUSTOM_CLICK_ACTION) {
            return;
        }

        WrapperPlayClientCustomClickAction packet = new WrapperPlayClientCustomClickAction(event);
        ResourceLocation id = packet.getId();

        if (!id.getNamespace().equals(DialogMenu.NAMESPACE)) {
            return;
        }

        event.setCancelled(true);

        Player player = event.getPlayer();

        if (player == null) {
            return;
        }

        String[] path = id.getKey().split("/");

        if (path.length != 3 || !path[0].equals("dialog")) {
            return;
        }

        int session;

        try {
            session = Integer.parseInt(path[1]);
        } catch (NumberFormatException e) {
            return;
        }

        String target = path[2];
        DialogResponse response = new DialogResponse(packet.getPayload());

        Bukkit.getServer().getScheduler().runTask(Kiban.getInstance(), () -> this.click(player, session, target, response));
    }

    private void click(Player player, int session, String target, DialogResponse response) {
        if (!player.isOnline()) {
            return;
        }

        MenuModule module = Kiban.getInstance().getModule(MenuModule.class);
        OpenDialog open = module.getDialogById(player.getUniqueId());

        if (open == null || open.getSession() != session) {
            return;
        }

        boolean closing = target.equals("exit") || target.equals("confirm");
        DialogButton button = switch (target) {
            case "exit" -> open.getExitButton();
            case "confirm" -> open.getConfirmButton();
            default -> this.getButton(open, target);
        };

        if (button == null) {
            return;
        }

        boolean refresh = open.applyInputs(player, response);

        if (module.getDialogById(player.getUniqueId()) != open) {
            return;
        }

        button.onClick(player, response);

        if (module.getDialogById(player.getUniqueId()) != open) {
            return;
        }

        if (closing) {
            open.getMenu().close(player);
        } else if (refresh || button.isRefresh(player)) {
            open.getMenu().update(player);
        }
    }

    private DialogButton getButton(OpenDialog open, String target) {
        try {
            int index = Integer.parseInt(target);

            return index >= 0 && index < open.getButtons().size() ? open.getButtons().get(index) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    private void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        OpenDialog open = Kiban.getInstance().getModule(MenuModule.class).removeDialog(player.getUniqueId());

        if (open != null) {
            open.getMenu().onClose(player);
        }
    }
}
