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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @author ROH0N
 */
@Getter
public abstract class SingleFileRepository<T> {

    private static final Logger LOGGER = Logger.getLogger("Kiban");


    private final Class<T> clazz;
    private final File file;
    private final Type listType;

    public SingleFileRepository(Class<T> clazz, File file) {
        this.clazz = clazz;
        this.file = file;
        this.listType = TypeToken.getParameterized(List.class, clazz).getType();

        if (!this.file.exists()) {
            this.update(Collections.emptyList());
        }
    }

    public List<T> findAll() {

        try (JsonReader reader = new JsonReader(new FileReader(this.file))) {
            List<T> result = GsonUtil.instance.fromJson(reader, this.listType);
            return result != null ? result : new ArrayList<>();
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to read " + this.file.getName(), e);
            return new ArrayList<>();
        }
    }

    public void update(List<T> values) {

        try (JsonWriter writer = new JsonWriter(new FileWriter(this.file))) {
            writer.setIndent(GsonUtil.PRETTY_PRINT_INDENT);
            GsonUtil.instance.toJson(values, this.listType, writer);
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
