package gg.saki.kiban.visibility;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.module.KibanModule;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;

import java.util.ArrayList;
import java.util.List;

public final class VisibilityModule extends KibanModule<Kiban> {

    private final List<VisibilityAdapter> adapters = new ArrayList<>();

    @Override
    public void onEnable(Kiban kiban) {
    }

    @Override
    public void onDisable(Kiban kiban) {
    }

    @Override
    public List<Listener> getListeners() {
        List<Listener> toReturn = new ArrayList<>();

        toReturn.add(new VisibilityListener());

        return toReturn;
    }

    public void update(Player player, Player target) {
        for (VisibilityAdapter adapter : this.adapters) {

            boolean visibility = adapter.isAbleToSee(player, target);

            if (visibility && !player.canSee(target)) {
                player.showPlayer(target);
            } else if (!visibility && player.canSee(target)) {
                player.hidePlayer(target);
            }

            visibility = adapter.isAbleToSee(target, player);

            if (visibility && !target.canSee(player)) {
                target.showPlayer(player);
            } else if (!visibility && target.canSee(player)) {
                target.hidePlayer(player);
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

    public List<VisibilityAdapter> getAdapters() {
        return this.adapters;
    }
}
