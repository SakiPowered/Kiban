package gg.saki.kiban.util.gson.adapter;

import com.google.gson.JsonParseException;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.Base64;

/**
 * @author ROH0N
 */
public class ItemStackArrayAdapter extends TypeAdapter<ItemStack[]> {

    @Override
    public void write(JsonWriter out, ItemStack[] value) throws IOException {
        if (value == null) {
            out.nullValue();
            return;
        }

        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("size", value.length);

        for (int i = 0; i < value.length; i++) {
            if (!ItemStackAdapter.isEmpty(value[i])) {
                yaml.set("items." + i, value[i]);
            }
        }

        out.value(yaml.saveToString());
    }

    @Override
    public ItemStack[] read(JsonReader in) throws IOException {
        if (in.peek() == JsonToken.NULL) {
            in.nextNull();
            return null;
        }

        String data = in.nextString();
        ItemStack[] items;

        if (data.startsWith("size:")) {
            try {
                YamlConfiguration yaml = new YamlConfiguration();
                yaml.loadFromString(data);

                items = new ItemStack[Math.max(0, yaml.getInt("size"))];

                for (int i = 0; i < items.length; i++) {
                    items[i] = yaml.getItemStack("items." + i);
                }
            } catch (InvalidConfigurationException e) {
                throw new JsonParseException("Invalid ItemStack array data", e);
            }
        } else {
            items = readPaper(data);
        }

        for (int i = 0; i < items.length; i++) {
            if (ItemStackAdapter.isEmpty(items[i])) {
                items[i] = null;
            }
        }

        return items;
    }

    private static ItemStack[] readPaper(String data) {
        try {
            return (ItemStack[]) ItemStack.class.getMethod("deserializeItemsFromBytes", byte[].class).invoke(null, (Object) Base64.getDecoder().decode(data));
        } catch (NoSuchMethodException e) {
            throw new JsonParseException("ItemStack array data was saved in Paper's format and can only be read on Paper");
        } catch (InvocationTargetException e) {
            throw new JsonParseException("Invalid ItemStack array data", e.getCause());
        } catch (IllegalArgumentException | IllegalAccessException e) {
            throw new JsonParseException("Invalid ItemStack array data", e);
        }
    }
}
