package gg.saki.kiban.nametag.thread;

import java.util.logging.Level;
import com.lunarclient.apollo.Apollo;
import gg.saki.kiban.Kiban;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import gg.saki.kiban.nametag.NameTagModule;
import gg.saki.kiban.nametag.NameTag;

/**
 * @author ROH0N
 */
public class NameTagThread extends Thread {

    public NameTagThread() {
        super("Kiban - NameTag Thread");
        this.setDaemon(true);
    }

    @Override
    public void run() {

        while (true) {

            if (Kiban.getInstance().getModule(NameTagModule.class).getAdapter() != null && Kiban.getInstance().isAlive()) {

                for (Player player : Bukkit.getServer().getOnlinePlayers()) {

                    NameTag nameTag = Kiban.getInstance().getModule(NameTagModule.class).getNameTagByPlayer(player);

                    if (nameTag == null) {
                        continue;
                    }

                    if (!nameTag.isLunar() && Kiban.getInstance().isLunarClientEnabled()) {
                        try {
                            Apollo.getPlayerManager()
                                    .getPlayer(player.getUniqueId())
                                    .ifPresent(apolloPlayer -> {
                                        nameTag.setApolloPlayer(apolloPlayer);
                                        for (Player other : Bukkit.getServer().getOnlinePlayers()) {
                                            nameTag.addUpdates(other.getUniqueId());
                                        }
                                    });
                        } catch (Throwable ignored) {
                        }
                    }

                    Bukkit.getServer().getScheduler().runTask(Kiban.getInstance(), () -> {
                        try {
                            nameTag.update(player);
                        } catch (Exception e) {
                            Kiban.getInstance().getLogger().log(Level.SEVERE, "Failed to update the name tag for " + player.getName(), e);
                            Kiban.getInstance().getModule(NameTagModule.class).destroy(player);
                        }
                    });

                }

            }

            try {
                Thread.sleep(250L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

        }

    }

}
