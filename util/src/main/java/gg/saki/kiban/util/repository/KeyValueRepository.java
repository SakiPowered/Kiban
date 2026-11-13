package gg.saki.kiban.util.repository;

import java.util.logging.Logger;
import java.util.logging.Level;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import gg.saki.kiban.gson.GsonUtil;
import lombok.Getter;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

/**
 * @author ROH0N
 */
@Getter
public abstract class KeyValueRepository<K, V> {

    private static final Logger LOGGER = Logger.getLogger("Kiban");


    private final Class<? extends K> keyClass;
    private final Class<? extends V> valueClass;
    private final File file;
    private final Type mapType;

    public KeyValueRepository(Class<? extends K> keyClass, Class<? extends V> valueClass, File file) {
        this.keyClass = keyClass;
        this.valueClass = valueClass;
        this.file = file;
        this.mapType = TypeToken.getParameterized(Map.class, keyClass, valueClass).getType();

        if (!this.file.exists()) {
            this.update(new HashMap<>());
        }
    }

    public Map<K, V> findAll() {

        try (JsonReader reader = new JsonReader(new FileReader(this.file))) {
            Map<K, V> result = GsonUtil.instance.fromJson(reader, this.mapType);
            return result != null ? result : new HashMap<>();
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to read " + this.file.getName(), e);
            return new HashMap<>();
        }
    }

    public void update(Map<K, V> values) {

        try (JsonWriter writer = new JsonWriter(new FileWriter(this.file))) {
            writer.setIndent(GsonUtil.PRETTY_PRINT_INDENT);
            GsonUtil.instance.toJson(values, this.mapType, writer);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to save " + this.file.getName(), e);
        }
    }

    public void delete() {

        if (!this.file.exists()) {
            return;
        }

        this.file.delete();
    }
}
