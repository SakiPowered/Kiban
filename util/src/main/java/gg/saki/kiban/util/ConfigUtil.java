package gg.saki.kiban.util;

import java.util.logging.Logger;
import java.util.logging.Level;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.dataformat.yaml.YAMLGenerator;
import gg.saki.kiban.gson.GsonUtil;
import gg.saki.kiban.util.config.Config;
import gg.saki.kiban.util.config.ConfigType;
import lombok.experimental.UtilityClass;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author ROH0N
 */
@UtilityClass
public class ConfigUtil {

    private final Logger LOGGER = Logger.getLogger("Kiban");


    private final Map<String, Map<String, Config>> cache = new HashMap<>();
    private final Map<Class<?>, Config> byClass = new HashMap<>();

    public Config getByClass(Class<?> clazz) {
        return byClass.get(clazz);
    }

    public List<Config> getByPlugin(String plugin) {
        Map<String, Config> pluginCache = cache.get(plugin.toLowerCase());
        if (pluginCache == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(pluginCache.values());
    }

    public Config getByPluginAndName(String plugin, String name) {

        if (!cache.containsKey(plugin.toLowerCase())) {
            return null;
        }

        Map<String, Config> pluginCache = cache.get(plugin.toLowerCase());
        if (pluginCache == null) {
            return null;
        }

        return pluginCache.get(name.toLowerCase());
    }

    @SuppressWarnings("unchecked")
    public <T> T register(String name, String plugin, File dataFolder, Config config) {

        if (!Config.class.isAssignableFrom(config.getClass())) {
            throw new IllegalStateException(config.getClass().getSimpleName() + " is not a Config!");
        }

        if (dataFolder.exists() && !dataFolder.isDirectory()) {
            throw new IllegalStateException("Failed to load " + name + config.getType().getFormat() + ": " + dataFolder.getName() + " is not a directory!");
        }

        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }

        File file = new File(dataFolder.getAbsolutePath() + "/" + name + config.getType().getFormat());

        T toReturn;

        if (!file.exists()) {

            try (FileWriter writer = new FileWriter(file)) {

                if (config.getType() == ConfigType.JSON) {
                    writer.write(GsonUtil.instance.toJson(config));
                } else {
                    ObjectMapper mapper = new ObjectMapper(new YAMLFactory().disable(YAMLGenerator.Feature.WRITE_DOC_START_MARKER));

                    writer.write(mapper.writeValueAsString(config));
                }
            } catch (Exception ex) {
                LOGGER.log(Level.SEVERE, "Failed to save config", ex);
            }

            toReturn = (T) config;
        } else {
            if (config.getType() == ConfigType.JSON) {
                try (FileReader reader = new FileReader(file)) {
                    toReturn = (T) GsonUtil.instance.fromJson(reader, config.getClass());
                } catch (IOException e) {
                    throw new RuntimeException("Failed to read JSON config: " + file.getName(), e);
                }
            } else {
                ObjectMapper mapper = new ObjectMapper(new YAMLFactory().disable(YAMLGenerator.Feature.WRITE_DOC_START_MARKER));

                try {
                    toReturn = (T) mapper.readValue(file, (Class<T>) config.getClass());
                } catch (IOException e) {
                    throw new RuntimeException("Failed to read YAML config: " + file.getName(), e);
                }
            }
        }

        if (!(toReturn instanceof Config)) {
            throw new IllegalStateException("?");
        }

        Config configToReturn = (Config) toReturn;
        configToReturn.setFile(file);

        cache.putIfAbsent(plugin.toLowerCase(), new HashMap<>());
        cache.get(plugin.toLowerCase()).put(name, configToReturn);
        byClass.put(config.getClass(), configToReturn);

        return toReturn;
    }

    public void save(Config config) {

        if (config.getFile() != null && config.getFile().exists()) {
            config.getFile().delete();
        }

        if (config.getFile() == null) {
            return;
        }

        try (FileWriter writer = new FileWriter(config.getFile())) {

            if (config.getType() == ConfigType.JSON) {
                writer.write(GsonUtil.instance.toJson(config));
            } else {
                ObjectMapper mapper = new ObjectMapper(new YAMLFactory().disable(YAMLGenerator.Feature.WRITE_DOC_START_MARKER));

                writer.write(mapper.writeValueAsString(config));
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to save config", e);
        }
    }
}
