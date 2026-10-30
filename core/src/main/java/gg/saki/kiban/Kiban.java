package gg.saki.kiban;

import gg.saki.kiban.module.listener.ModuleListener;
import gg.saki.kiban.util.bukkit.ServerVersion;
import com.github.retrooper.packetevents.PacketEvents;
import io.github.retrooper.packetevents.factory.spigot.SpigotPacketEventsBuilder;
import gg.saki.kiban.bossbar.BossBarModule;
import gg.saki.kiban.command.CommandModule;
import gg.saki.kiban.entity.EntityModule;
import gg.saki.kiban.items.ItemModule;
import gg.saki.kiban.menu.MenuModule;
import gg.saki.kiban.module.KibanModule;
import gg.saki.kiban.module.ModuleHandler;
import gg.saki.kiban.nametag.NameTagModule;
import gg.saki.kiban.scoreboard.ScoreboardModule;
import gg.saki.kiban.tab.TabModule;
import gg.saki.kiban.timer.TimerModule;
import gg.saki.kiban.util.UtilModule;
import gg.saki.kiban.visibility.VisibilityModule;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Comparator;
import java.util.ServiceLoader;

public class Kiban extends JavaPlugin {

    @Getter private static KibanAI AI;
    @Getter private static Kiban instance;

    @Getter private boolean alive;

    private final ModuleHandler<Kiban> module = new ModuleHandler<>(this);

    @Override
    public void onLoad() {
        PacketEvents.setAPI(SpigotPacketEventsBuilder.build(this));
        PacketEvents.getAPI().load();
    }

    @Override
    public void onEnable() {
        instance = this;

        this.getServer().getPluginManager().registerEvents(new ModuleListener(), this);

        PacketEvents.getAPI().init();

        AI = this.loadAI();

        if (AI == null) {
            this.getLogger().severe("Failed to start Kiban, no KibanAI supports Minecraft " + ServerVersion.asString() + ".");
            this.getServer().shutdown();
            return;
        }

        AI.onEnable(this);

        AI.getNmsAI();
        AI.getEntityAI();

        this.getDataFolder().mkdirs();

        this.module.registerModule(new CommandModule());
        this.module.registerModule(new UtilModule());
        this.module.registerModule(new TabModule());
        this.module.registerModule(new MenuModule());
        this.module.registerModule(new EntityModule());
        this.module.registerModule(new NameTagModule());
        this.module.registerModule(new ScoreboardModule());
        this.module.registerModule(new VisibilityModule());
        this.module.registerModule(new TimerModule());
        this.module.registerModule(new ItemModule());
        this.module.registerModule(new BossBarModule());

        Bukkit.getServer().getScheduler().runTaskLater(this, () -> {
            this.alive = true;
        }, 40L);
    }

    @Override
    public void onDisable() {
        this.alive = false;

        PacketEvents.getAPI().terminate();

        AI.onDisable(this);
    }

    public boolean isWorldEditEnabled() {
        return Bukkit.getServer().getPluginManager().isPluginEnabled("WorldEdit");
    }

    public boolean isViaVersionEnabled() {
        return Bukkit.getServer().getPluginManager().isPluginEnabled("ViaVersion");
    }

    public boolean isLunarClientEnabled() {
        return Bukkit.getServer().getPluginManager().isPluginEnabled("Apollo-Bukkit");
    }

    public <T extends KibanModule<Kiban>> T getModule(Class<T> moduleClass) {
        return this.module.getModule(moduleClass);
    }

    private KibanAI loadAI() {
        int major = ServerVersion.getMajor();
        int minor = ServerVersion.getMinor();

        return ServiceLoader.load(KibanAI.class, this.getClassLoader()).stream()
                .filter(provider -> {
                    KibanVersion version = provider.type().getAnnotation(KibanVersion.class);

                    return version != null && version.major() == major && version.minor() <= minor;
                })
                .max(Comparator.comparingInt(provider -> provider.type().getAnnotation(KibanVersion.class).minor()))
                .map(provider -> {
                    this.getLogger().info("Kiban using " + provider.type().getPackageName() + " for Minecraft " + ServerVersion.asString() + ".");

                    return provider.get();
                }).orElse(null);
    }
}
