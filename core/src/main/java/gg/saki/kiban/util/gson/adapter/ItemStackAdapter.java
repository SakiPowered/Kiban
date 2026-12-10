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
public class ItemStackAdapter extends TypeAdapter<ItemStack> {

    @Override
    public void write(JsonWriter out, ItemStack value) throws IOException {
        if (isEmpty(value)) {
            out.nullValue();
            return;
        }

        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("item", value);

        out.value(yaml.saveToString());
    }

    @Override
    public ItemStack read(JsonReader in) throws IOException {
        if (in.peek() == JsonToken.NULL) {
            in.nextNull();
            return null;
        }

        String data = in.nextString();

        if (!data.startsWith("item:")) {
            return readPaper(data);
        }

        try {
            YamlConfiguration yaml = new YamlConfiguration();
            yaml.loadFromString(data);

            ItemStack item = yaml.getItemStack("item");

            return isEmpty(item) ? null : item;
        } catch (InvalidConfigurationException e) {
            throw new JsonParseException("Invalid ItemStack data", e);
        }
    }

    private static ItemStack readPaper(String data) {
        try {
            return (ItemStack) ItemStack.class.getMethod("deserializeBytes", byte[].class).invoke(null, (Object) Base64.getDecoder().decode(data));
        } catch (NoSuchMethodException e) {
            throw new JsonParseException("ItemStack data was saved in Paper's format and can only be read on Paper");
        } catch (InvocationTargetException e) {
            throw new JsonParseException("Invalid ItemStack data", e.getCause());
        } catch (IllegalArgumentException | IllegalAccessException e) {
            throw new JsonParseException("Invalid ItemStack data", e);
        }
    }

    static boolean isEmpty(ItemStack item) {
        return item == null || item.getType().isAir() || item.getAmount() <= 0;
    }
}
