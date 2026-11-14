package gg.saki.kiban.module;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.command.CommandModule;
import gg.saki.kiban.module.data.KibanModule;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author ROH0N
 */
public class ModuleHandler<T extends JavaPlugin> {

    public static final Set<ModuleHandler<?>> HANDLERS = ConcurrentHashMap.newKeySet();

    @Getter private final T plugin;

    @Getter private final Map<Class<? extends KibanModule>, KibanModule<T>> modules = new ConcurrentHashMap<>();

    public ModuleHandler(T plugin) {
        this.plugin = plugin;

        HANDLERS.add(this);
    }

    public void registerModule(KibanModule<T> module) {
        if (this.modules.putIfAbsent(module.getClass(), module) != null) {
            throw new IllegalStateException(module.getClass().getSimpleName() + " is already registered.");
        }

        module.setPlugin(this.plugin);

        module.onEnable(this.plugin);

        module.getCommands().forEach(Kiban.getInstance().getModule(CommandModule.class)::registerClass);
        module.getParameterAdapters().forEach(Kiban.getInstance().getModule(CommandModule.class)::registerAdapter);
        module.getListeners().forEach(it -> this.plugin.getServer().getPluginManager().registerEvents(it, this.plugin));
    }

    public <M extends KibanModule<T>> M getModule(Class<M> moduleClass) {
        return moduleClass.cast(this.modules.get(moduleClass));
    }
}
