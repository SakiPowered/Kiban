package gg.saki.kiban.util.player;

import com.github.retrooper.packetevents.PacketEvents;
import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.connection.UserConnection;
import gg.saki.kiban.Kiban;
import org.bukkit.entity.Player;

public class PlayerWrapper {

    public static int getProtocol(Player player) {
        if (Kiban.getInstance().isViaVersionEnabled()) {
            UserConnection connection = Via.getAPI().getConnection(player.getUniqueId());
            if (connection != null && connection.getProtocolInfo() != null) {
                return connection.getProtocolInfo().getProtocolVersion();
            } else {
                return 47;
            }
        } else if (PacketEvents.getAPI() != null) {
            return PacketEvents.getAPI().getPlayerManager().getClientVersion(player).getProtocolVersion();
        } else {
            return 47;
        }
    }
}
