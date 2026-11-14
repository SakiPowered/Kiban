package gg.saki.kiban.util;

import com.github.retrooper.packetevents.PacketEvents;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.gson.GsonUtil;
import gg.saki.kiban.module.data.KibanModule;
import gg.saki.kiban.util.bukkit.EnchantType;
import gg.saki.kiban.util.bungee.BungeeUtil;
import gg.saki.kiban.util.cuboid.Cuboid;
import gg.saki.kiban.util.gson.adapter.ColorAdapter;
import gg.saki.kiban.util.gson.adapter.ComponentAdapter;
import gg.saki.kiban.util.gson.adapter.CuboidAdapter;
import gg.saki.kiban.util.gson.adapter.ItemStackAdapter;
import gg.saki.kiban.util.gson.adapter.ItemStackArrayAdapter;
import gg.saki.kiban.util.gson.adapter.LocationAdapter;
import gg.saki.kiban.util.gson.adapter.NamedTextColorAdapter;
import gg.saki.kiban.util.gson.adapter.NamespacedKeyAdapter;
import gg.saki.kiban.util.gson.adapter.PotionEffectAdapter;
import gg.saki.kiban.util.gson.adapter.RegistryAdapter;
import gg.saki.kiban.util.gson.adapter.VectorAdapter;
import gg.saki.kiban.util.listener.ConnectionListener;
import gg.saki.kiban.util.listener.PromptListener;
import gg.saki.kiban.util.listener.SpawnerListener;
import gg.saki.kiban.util.listener.WorldEditPacketListener;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * @author ROH0N
 */
public class UtilModule extends KibanModule<Kiban> {

    @Override
    public void onEnable(Kiban kiban) {
        if (kiban.isWorldEditEnabled()) {
            PacketEvents.getAPI().getEventManager().registerListener(new WorldEditPacketListener());
        }

        GsonUtil.rebuild(builder -> builder
                .registerTypeHierarchyAdapter(ItemStack.class, new ItemStackAdapter())
                .registerTypeAdapter(ItemStack[].class, new ItemStackArrayAdapter())
                .registerTypeAdapter(PotionEffect.class, new PotionEffectAdapter())
                .registerTypeAdapter(Location.class, new LocationAdapter())
                .registerTypeAdapter(Cuboid.class, new CuboidAdapter())
                .registerTypeHierarchyAdapter(Vector.class, new VectorAdapter())
                .registerTypeHierarchyAdapter(Component.class, new ComponentAdapter())
                .registerTypeAdapter(NamedTextColor.class, new NamedTextColorAdapter())
                .registerTypeAdapter(Color.class, new ColorAdapter())
                .registerTypeAdapter(NamespacedKey.class, new NamespacedKeyAdapter())
                .registerTypeHierarchyAdapter(Sound.class, new RegistryAdapter<>(() -> Registry.SOUNDS))
                .registerTypeHierarchyAdapter(PotionEffectType.class, new RegistryAdapter<>(() -> Registry.EFFECT))
                .registerTypeHierarchyAdapter(Enchantment.class, new RegistryAdapter<>(EnchantType::registry))
                .enableComplexMapKeySerialization()
        );

        GsonUtil.addToPolymorphic(ConcurrentMap.class, ConcurrentHashMap.class, "concurrentHashMap");

        kiban.getServer().getMessenger().registerOutgoingPluginChannel(kiban, BungeeUtil.PROXY_CHANNEL);
    }

    @Override
    public void onDisable(Kiban kiban) {

    }

    @Override
    public List<Listener> getListeners() {
        return List.of(new ConnectionListener(), new SpawnerListener(), new PromptListener());
    }
}
