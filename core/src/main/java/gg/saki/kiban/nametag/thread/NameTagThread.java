package gg.saki.kiban.nametag.thread;

import gg.saki.kiban.Kiban;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import gg.saki.kiban.nametag.NameTagModule;
import gg.saki.kiban.nametag.NameTag;

public final class NameTagThread extends Thread {

    public NameTagThread() {
        super("Kiban - NameTag Thread");
        this.setDaemon(true);
    }

    @Override
    public void run() {

        while (true) {

            if (Kiban.getInstance().getModule(NameTagModule.class).getAdapter() != null && Kiban.getInstance().isAlive()) {

                for (Player player : Bukkit.getServer().getOnlinePlayers()) {

                    final NameTag nameTag = Kiban.getInstance().getModule(NameTagModule.class).getNameTagByPlayer(player);

                    if (nameTag == null) {
                        continue;
                    }

                    if (!nameTag.isLunar() && Kiban.getInstance().isLunarClientEnabled()) {
                        try {
                            com.lunarclient.apollo.Apollo.getPlayerManager()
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

                    Bukkit.getScheduler().runTask(Kiban.getInstance(), () -> {
                        try {
                            nameTag.update(player);
                        } catch (Exception ex) {
                            ex.printStackTrace();
                            Kiban.getInstance().getModule(NameTagModule.class).destroy(player);
                        }
                    });

                }

            }

            try {
                Thread.sleep(250L);
            } catch (InterruptedException ex) {
                ex.printStackTrace();
            }

        }

    }

}
