package gg.saki.kiban.tab.thread;

import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.tab.TabModule;
import gg.saki.kiban.tab.Tab;

/**
 * @author ROH0N
 */
public class TabThread extends Thread {

    public TabThread() {
        super("Kiban - Tab Thread");
        this.setDaemon(true);
    }

    @Override
    public void run() {

        while (true) {

            if (Kiban.getInstance().getModule(TabModule.class).getAdapter() != null && Kiban.getInstance().isAlive()) {

                for (Player it : Bukkit.getServer().getOnlinePlayers()) {

                    Tab tab = Kiban.getInstance().getModule(TabModule.class).getTabById(it.getUniqueId());

                    if (tab == null) {
                        continue;
                    }

                    try {
                        tab.update();
                    } catch (Exception e) {
                        Kiban.getInstance().getLogger().log(Level.SEVERE, "Failed to update the tab for " + it.getName(), e);
                        Kiban.getInstance().getModule(TabModule.class).destroy(it);
                    }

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
