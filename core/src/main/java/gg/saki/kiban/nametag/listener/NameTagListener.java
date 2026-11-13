package gg.saki.kiban.nametag.listener;

import gg.saki.kiban.Kiban;
import com.lunarclient.apollo.Apollo;
import com.lunarclient.apollo.player.ApolloPlayer;
import gg.saki.kiban.nametag.NameTag;
import gg.saki.kiban.nametag.NameTagModule;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.potion.PotionEffectType;

import java.util.Optional;

/**
 * @author ROH0N
 */
public class NameTagListener implements Listener {

    @EventHandler(priority = EventPriority.HIGH)
    private void onPlayerJoin(PlayerJoinEvent event) {

        NameTag tag = Kiban.getInstance().getModule(NameTagModule.class).create(event.getPlayer());

        Optional<ApolloPlayer> apolloPlayer = Apollo.getPlayerManager().getPlayer(event.getPlayer().getUniqueId());

        if (Kiban.getInstance().isLunarClientEnabled() && apolloPlayer.isPresent()) {
            tag.setApolloPlayer(apolloPlayer.get());
        }

        Kiban.getInstance().getModule(NameTagModule.class).updateAll(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    private void onPlayerQuit(PlayerQuitEvent event) {
        Kiban.getInstance().getModule(NameTagModule.class).destroy(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    private void onPlayerDeath(PlayerDeathEvent event) {
        if (event.getEntity().hasPotionEffect(PotionEffectType.INVISIBILITY)) {
            Kiban.getInstance().getModule(NameTagModule.class).updateAll(event.getEntity());
        }
    }

}
