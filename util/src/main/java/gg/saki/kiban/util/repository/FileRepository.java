package gg.saki.kiban.util.repository;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import gg.saki.kiban.gson.GsonUtil;
import lombok.Getter;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
public abstract class FileRepository<T> {

    @Getter private final Class<T> clazz;
    @Getter private final File container;

    public FileRepository(Class<T> clazz, File container) {
        this.clazz = clazz;
        this.container = container;
        this.container.mkdir();
    }

    public abstract File getFile(T type);

    public List<T> findAll() {

        File[] files = this.container.listFiles();
        if (files == null) {
            return Collections.emptyList();
        }

        List<T> result = new ArrayList<>();

        for (File file : files) {
            if (file == null) {
                continue;
            }

            try (JsonReader reader = new JsonReader(new FileReader(file))) {
                T value = GsonUtil.instance.fromJson(reader, this.clazz);

                if (value != null) {
                    result.add(value);
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }

        return result;
    }

    public void updateById(T type) {

        try (JsonWriter writer = new JsonWriter(new FileWriter(this.getFile(type)))) {
            writer.setIndent(GsonUtil.PRETTY_PRINT_INDENT);
            GsonUtil.instance.toJson(type, this.clazz, writer);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public void deleteById(T type) {

        File file = this.getFile(type);

        if (!file.exists()) {
            return;
        }

        file.delete();
    }
}
