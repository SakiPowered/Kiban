package gg.saki.kiban.menu.button.type;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.menu.Menu;
import gg.saki.kiban.menu.button.Button;
import gg.saki.kiban.util.item.ItemBuilder;
import lombok.Data;
import org.apache.commons.lang.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;

@Data
public abstract class LoadingButton extends Button {

    protected final Menu menu;
    protected long await;

    private boolean completed = true;

    private int dots = 1;
    private BukkitTask task;
    private BukkitTask dotsTask;

    public LoadingButton(Menu menu, long await) {
        this.menu = menu;
        this.await = await;
    }

    public void execute(Player player, Runnable runnable) {
        this.completed = false;

        if (player.getOpenInventory() == null) {
            this.menu.open(player);
        }

        this.dotsTask = Bukkit.getServer().getScheduler().runTaskTimer(Kiban.getInstance(), () -> {

            if (this.dots++ >= 3) {
                this.dots = 1;
            }

            if (!player.isOnline()) {
                return;
            }

            this.menu.update(player);
        }, 0L, 20L);

        this.task = Bukkit.getServer().getScheduler().runTaskAsynchronously(Kiban.getInstance(), () -> {
            runnable.run();

            Bukkit.getServer().getScheduler().runTaskLater(Kiban.getInstance(), () -> {
                LoadingButton.this.destroy();
                LoadingButton.this.completed = true;

                if (!player.isOnline()) {
                    return;
                }

                LoadingButton.this.queueUpdate(player);
                LoadingButton.this.menu.update(player);
            }, LoadingButton.this.await);
        });
    }

    private void destroy() {
        if (this.task != null) {
            this.task.cancel();
        }
        if (this.dotsTask != null) {
            this.dotsTask.cancel();
        }

        this.task = null;
        this.dotsTask = null;
    }

    @Override
    public ItemStack getItem(Player player) {

        if (this.completed) {
            return this.getLoadedItem(player);
        }

        return ItemBuilder.of(Material.BEDROCK).name("<green><b>Loading" + StringUtils.repeat(".", this.dots)).build();
    }

    @Override
    public void onClick(Player player, InventoryClickEvent event) {

        if (this.completed) {
            this.onLoadedClick(player, event);
            return;
        }

        this.onLoadingClick(player, event);
    }

    public abstract ItemStack getLoadedItem(Player player);

    public abstract void onLoadedClick(Player player, InventoryClickEvent event);
    public abstract void onLoadingClick(Player player, InventoryClickEvent event);

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}
