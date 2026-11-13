package gg.saki.kiban.menu.scheduler;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.menu.Menu;
import gg.saki.kiban.menu.MenuModule;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/**
 * @author ROH0N
 */
public class MenuScheduler implements Runnable {

    private int tick = 0;
    private int baseTick = 0;

    @Override
    public void run() {

        if (this.baseTick > 20) {
            this.baseTick = 0;
        } else {
            this.baseTick++;
        }

        if (this.tick == 1000) {
            this.tick = 0;
        } else {
            this.tick++;
        }


        for (Menu menu : Kiban.getInstance().getModule(MenuModule.class).getAllMenus()) {

            if (!menu.isAutoRefresh()) {
                continue;
            }

            if (menu.isClosed()) {
                continue;
            }

            if (menu.getAutoRefreshTick() <= 20) {

                if (menu.getAutoRefreshTick() != this.baseTick) {
                    continue;
                }

            } else {

                if (this.tick % menu.getAutoRefreshTick() != 0) {
                    continue;
                }

            }

            Player player = Bukkit.getServer().getPlayer(menu.getUuid());
            if (player != null) {

                if (player.getOpenInventory().getTopInventory() != menu.getInventory()) {
                    continue;
                }

                menu.onUpdate();
                menu.setRequiresUpdate(true);
                menu.update(player);
            }
        }

    }

}
