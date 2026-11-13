package gg.saki.kiban.module.data;

import gg.saki.kiban.command.data.parameter.ParameterAdapter;
import lombok.Getter;
import lombok.Setter;
import lombok.SneakyThrows;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * @author ROH0N
 */
public abstract class KibanModule<T extends JavaPlugin> {

    @Getter @Setter private T plugin;

    private File file;
    private FileConfiguration config;

    public abstract void onEnable(T plugin);
    public abstract void onDisable(T plugin);

    public void onLateLoad(T plugin) {
    }

    public void onSave(T plugin) {
    }

    public List<Class<?>> getCommands() {
        return List.of();
    }

    public Map<Class<?>, ParameterAdapter<?>> getParameterAdapters() {
        return Map.of();
    }

    public List<Listener> getListeners() {
        return List.of();
    }

    public FileConfiguration getConfig() {
        if (this.config == null) {
            String path = "module/" + this.getClass().getSimpleName().replace("Module", "").toLowerCase() + ".yml";

            this.file = new File(this.plugin.getDataFolder(), path);

            if (!this.file.exists() && this.plugin.getResource(path) != null) {
                this.plugin.saveResource(path, false);
            }

            this.config = YamlConfiguration.loadConfiguration(this.file);
        }

        return this.config;
    }

    @SneakyThrows
    public void saveConfig() {
        if (this.config == null) {
            return;
        }

        this.config.save(this.file);
    }
}
