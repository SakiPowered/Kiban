package gg.saki.kiban.module.listener;

import gg.saki.kiban.module.ModuleHandler;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.event.server.PluginEnableEvent;

/**
 * @author ROH0N
 */
public class ModuleListener implements Listener {

    @EventHandler
    public void onPluginEnable(PluginEnableEvent event) {
        for (ModuleHandler<?> handler : ModuleHandler.HANDLERS) {
            if (handler.getPlugin() != event.getPlugin()) {
                continue;
            }

            handler.getModules().values().forEach(it -> it.onLateLoad(it.getPlugin()));

            handler.getPlugin().getServer().getScheduler().runTaskTimerAsynchronously(handler.getPlugin(), () -> handler.getModules().values().forEach(it -> {
                it.onSave(it.getPlugin());
            }), 5L * (60L * 20L), 5L * (60L * 20L));

            handler.getPlugin().getLogger().info("Registered " + handler.getModules().size() + " modules.");
        }
    }

    @EventHandler
    public void onPluginDisable(PluginDisableEvent event) {
        for (ModuleHandler<?> handler : ModuleHandler.HANDLERS) {
            if (handler.getPlugin() != event.getPlugin()) {
                continue;
            }

            handler.getModules().values().stream().toList().reversed().forEach(it -> {
                it.onDisable(it.getPlugin());

                it.saveConfig();
            });

            ModuleHandler.HANDLERS.remove(handler);
        }
    }
}
