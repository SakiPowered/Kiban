package gg.saki.kiban.util.listener;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientTabComplete;
import gg.saki.kiban.Kiban;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;

import java.util.Arrays;
import java.util.List;

/**
 * @author ROH0N
 */
public class WorldEditPacketListener extends PacketListenerAbstract implements Listener {

    private static final List<String> BLOCKED = Arrays.asList("targetoffset", "brush", "br", "to");

    public WorldEditPacketListener() {
        super(PacketListenerPriority.NORMAL);
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {

        if (event.getPacketType() != PacketType.Play.Client.TAB_COMPLETE) {
            return;
        }

        Player player = event.getPlayer();
        if (player == null || player.isOp()) {
            return;
        }

        String text = new WrapperPlayClientTabComplete(event).getText();
        if (text == null) {
            return;
        }

        String command = null;
        for (String attempt : BLOCKED) {
            if (text.regionMatches(true, 0, "/" + attempt, 0, attempt.length() + 1)) {
                command = attempt;
                break;
            }
        }

        if (command == null) {
            return;
        }

        event.setCancelled(true);
        Kiban.getInstance().getLogger().info(
                "Prevented " + player.getName() + " from executing " + command);
    }
}
