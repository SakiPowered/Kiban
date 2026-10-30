package gg.saki.kiban.util.bungee;

import gg.saki.kiban.Kiban;
import lombok.experimental.UtilityClass;
import org.bukkit.entity.Player;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;

@UtilityClass
public class BungeeUtil {

    public String PROXY_CHANNEL = "BungeeCord";


    public void sendToServer(Player player, String server) {
        try {
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            DataOutputStream output = new DataOutputStream(stream);

            output.writeUTF("Connect");
            output.writeUTF(server);

            player.sendPluginMessage(Kiban.getInstance(), PROXY_CHANNEL, stream.toByteArray());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
