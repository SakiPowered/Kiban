package gg.saki.kiban.visibility;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.module.data.KibanModule;
import gg.saki.kiban.visibility.adapter.VisibilityAdapter;
import gg.saki.kiban.visibility.listener.VisibilityListener;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ROH0N
 */
public class VisibilityModule extends KibanModule<Kiban> {

    @Getter private final List<VisibilityAdapter> adapters = new ArrayList<>();

    @Override
    public void onEnable(Kiban kiban) {
    }

    @Override
    public void onDisable(Kiban kiban) {
    }

    @Override
    public List<Listener> getListeners() {
        return List.of(new VisibilityListener());
    }

    public void update(Player player, Player target) {
        for (VisibilityAdapter adapter : this.adapters) {
            boolean visibility = adapter.isAbleToSee(player, target);

            if (visibility && !player.canSee(target)) {
                player.showPlayer(this.getPlugin(), target);
            } else if (!visibility && player.canSee(target)) {
                player.hidePlayer(this.getPlugin(),target);
            }

            visibility = adapter.isAbleToSee(target, player);

            if (visibility && !target.canSee(player)) {
                target.showPlayer(this.getPlugin(),player);
            } else if (!visibility && target.canSee(player)) {
                target.hidePlayer(this.getPlugin(),player);
            }
        }

    }

    public void updateAll(Player player) {
        if (this.adapters.isEmpty()) {
            return;
        }

        for (Player onlinePlayer : Bukkit.getServer().getOnlinePlayers()) {
            this.update(player, onlinePlayer);
        }
    }

    public void addAdapter(VisibilityAdapter adapter) {
        this.adapters.add(adapter);
    }
}
