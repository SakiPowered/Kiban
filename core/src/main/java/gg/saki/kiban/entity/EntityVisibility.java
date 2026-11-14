package gg.saki.kiban.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.WordUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import java.util.function.Predicate;

/**
 * @author ROH0N
 */
@Getter
@RequiredArgsConstructor
public enum EntityVisibility {

    HIDDEN(entity -> {
        entity.sendToAll(player -> entity.sendDestroyPacket(player));
        entity.getViewers().clear();

        return true;
    }),

    VISIBLE_SELF(entity -> {
        entity.getSelfHandledViewers().forEach(self -> {
            Player player = Bukkit.getPlayer(self);

            if (!entity.getLocation().getWorld().equals(player.getWorld())) {
                return;
            }

            if (entity.getDistanceSquared(player.getLocation()) > Entity.DISTANCE) {
                return;
            }

            entity.getViewers().add(player.getUniqueId());
            entity.sendCreatePacket(player);
        });

        return true;
    }),

    VISIBLE(entity -> {
        Bukkit.getServer().getOnlinePlayers().forEach(player -> {
            if (!entity.getLocation().getWorld().equals(player.getWorld())) {
                return;
            }

            if (entity.getDistanceSquared(player.getLocation()) > Entity.DISTANCE) {
                return;
            }

            entity.getViewers().add(player.getUniqueId());
            entity.sendCreatePacket(player);
        });

        return true;
    });

    private final Predicate<Entity> action;
    private String displayName = null;

    public String getDisplayName() {
        if (this.displayName == null) {
            this.displayName = WordUtils.capitalizeFully(this.name().replace("_", " ").toLowerCase());
        }

        return this.displayName;
    }
}
