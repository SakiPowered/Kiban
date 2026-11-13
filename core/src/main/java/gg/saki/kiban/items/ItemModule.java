package gg.saki.kiban.items;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.module.data.KibanModule;
import gg.saki.kiban.items.data.item.Item;
import gg.saki.kiban.items.data.layout.ItemLayout;
import gg.saki.kiban.items.listener.ItemListener;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * @author ROH0N
 */
public class ItemModule extends KibanModule<Kiban> {

    private final Map<String, Item> items = new HashMap<>();
    private final Map<UUID, ItemLayout> layouts = new HashMap<>();


    @Override
    public void onEnable(Kiban kiban) {

    }

    @Override
    public void onDisable(Kiban kiban) {

    }

    @Override
    public List<Listener> getListeners() {
        List<Listener> toReturn = new ArrayList<>();

        toReturn.add(new ItemListener());

        return toReturn;
    }

    public ItemLayout getItemLayout(UUID uuid) {
        return this.layouts.get(uuid);
    }

    public void setItemLayout(UUID uuid, ItemLayout layout) {
        Player player = Bukkit.getPlayer(uuid);

        if (!layout.isValid(player)) {
            return;
        }

        layout.apply(player);

        this.layouts.put(uuid, layout);
    }

    public void removeItemLayout(UUID uuid) {
        this.layouts.remove(uuid);
    }

    public void registerItem(Item item) {
        if (item instanceof Listener) {
            Kiban.getInstance().getServer().getPluginManager().registerEvents((Listener) item, Kiban.getInstance());
        }

        this.items.put(item.getClass().getSimpleName().replace("Item", ""), item);
    }

    public Item getItem(Player player, ItemStack itemStack) {
        for (Item item : this.items.values()) {
            if (!item.isSimilar(player, itemStack)) {
                continue;
            }

            return item;
        }

        return null;
    }
}
