package gg.saki.kiban.entity.storage;

import gg.saki.kiban.entity.Entity;
import gg.saki.kiban.entity.EntityStorage;
import gg.saki.kiban.gson.GsonUtil;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class FlatFileEntityStorage implements EntityStorage {

    private final JavaPlugin instance;
    private final File container;

    public FlatFileEntityStorage(JavaPlugin instance) {
        this.instance = instance;
        this.container = new File(this.instance.getDataFolder().getAbsolutePath() + "/entities");
        ensureContainer();
    }

    @Override
    public String getName() {
        String name = this.container.getName();
        int lastDot = name.lastIndexOf('.');
        String nameWithoutExtension = (lastDot == -1) ? name : name.substring(0, lastDot);
        return nameWithoutExtension + " container";
    }

    @Override
    public List<Entity> findAll() {
        File[] files = this.container.listFiles();
        if (files == null) {
            files = new File[0];
        }

        return Arrays.stream(files)
                .filter(Objects::nonNull)
                .map(file -> {
                    try (FileReader reader = new FileReader(file)) {
                        return GsonUtil.instance.fromJson(reader, Entity.class);
                    } catch (Exception e) {
                        instance.getLogger().severe("[Entities] Failed to load entity from file: " + file.getName());
                        e.printStackTrace();
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public void updateById(Entity entity) {
        File file = new File(this.container.getAbsolutePath() + "/" + entity.getSerializedName() + ".json");

        try {
            if (!file.exists()) {
                file.createNewFile();
            }
        } catch (IOException ex) {
            ex.printStackTrace();
            return;
        }

        try (FileWriter writer = new FileWriter(file)) {
            writer.write(GsonUtil.instance.toJson(entity));
        } catch (IOException ex) {
            ex.printStackTrace();
            return;
        }
    }

    @Override
    public void deleteById(Entity entity) {
        File file = new File(this.container.getAbsolutePath() + "/" + entity.getSerializedName() + ".json");

        if (!file.exists()) {
            return;
        }

        file.delete();
    }

    @Override
    public int updateAll(Entity... entities) {
        ensureContainer();

        BigDecimal sum = BigDecimal.ZERO;
        for (Entity it : entities) {
            BigDecimal result;
            try {
                this.updateById(it);
                result = BigDecimal.ONE;
            } catch (Exception ex) {
                ex.printStackTrace();
                result = BigDecimal.ZERO;
            }
            sum = sum.add(result);
        }

        return sum.intValue();
    }

    private void ensureContainer() {
        if (this.container.exists()) {
            return;
        }

        this.container.mkdirs();
    }
}
