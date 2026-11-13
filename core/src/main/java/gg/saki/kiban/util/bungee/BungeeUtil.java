package gg.saki.kiban.util.bungee;

import java.util.logging.Level;
import gg.saki.kiban.Kiban;
import lombok.experimental.UtilityClass;
import org.bukkit.entity.Player;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;

/**
 * @author ROH0N
 */
@UtilityClass
public class BungeeUtil {

    public final String PROXY_CHANNEL = "BungeeCord";


    public void sendToServer(Player player, String server) {
        try {
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            DataOutputStream output = new DataOutputStream(stream);

            output.writeUTF("Connect");
            output.writeUTF(server);

            player.sendPluginMessage(Kiban.getInstance(), PROXY_CHANNEL, stream.toByteArray());

        } catch (Exception e) {
            Kiban.getInstance().getLogger().log(Level.SEVERE, "Failed to send " + player.getName() + " to " + server, e);
        }
    }
}
