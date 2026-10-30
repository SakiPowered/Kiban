package gg.saki.kiban.util;

import com.github.retrooper.packetevents.PacketEvents;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.module.KibanModule;
import gg.saki.kiban.util.bungee.BungeeUtil;
import gg.saki.kiban.util.gson.adapter.*;
import gg.saki.kiban.util.item.ItemUtil;
import gg.saki.kiban.util.listener.*;
import org.bukkit.event.Listener;

import org.bukkit.World;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

import java.util.ArrayList;
import java.util.List;

public class UtilModule extends KibanModule<Kiban> {

    @Override
    public void onEnable(Kiban kiban) {
        if (kiban.isWorldEditEnabled()) {
            PacketEvents.getAPI().getEventManager().registerListener(new WorldEditPacketListener());
        }

        PacketEvents.getAPI().getEventManager().registerListener(new ConversationListener());

        gg.saki.kiban.gson.GsonUtil.rebuild(builder -> {
            builder.registerTypeHierarchyAdapter(PotionEffect.class, new PotionEffectAdapter());
            builder.registerTypeHierarchyAdapter(ItemStack.class, new ItemStackAdapter());
            builder.registerTypeHierarchyAdapter(Location.class, new LocationAdapter());
            builder.registerTypeHierarchyAdapter(World.class, new WorldJsonAdapter());
        });

        ItemUtil.init();

        kiban.getServer().getMessenger().registerOutgoingPluginChannel(kiban, BungeeUtil.PROXY_CHANNEL);
    }

    @Override
    public void onDisable(Kiban kiban) {

    }

    @Override
    public List<Listener> getListeners() {
        List<Listener> toReturn = new ArrayList<>();

        toReturn.add(new ConnectionListener());
        toReturn.add(new SpawnerListener());

        return toReturn;
    }
}
