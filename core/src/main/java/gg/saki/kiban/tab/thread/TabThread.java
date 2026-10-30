package gg.saki.kiban.tab.thread;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.tab.TabModule;
import gg.saki.kiban.tab.Tab;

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
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        Kiban.getInstance().getModule(TabModule.class).destroy(it);
                    }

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
