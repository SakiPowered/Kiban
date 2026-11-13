package gg.saki.kiban.nametag.listener;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.nametag.NameTagModule;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.potion.PotionEffectType;

/**
 * @author ROH0N
 */
public class NameTagInvisibilityListener implements Listener {

    @EventHandler(priority = EventPriority.MONITOR)
    private void onPotionEffect(EntityPotionEffectEvent event) {
        if (event.getModifiedType() != PotionEffectType.INVISIBILITY) {
            return;
        }

        if (!(event.getEntity() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getEntity();

        Bukkit.getServer().getScheduler().runTask(Kiban.getInstance(),
                () -> Kiban.getInstance().getModule(NameTagModule.class).updateAll(player));
    }
}
