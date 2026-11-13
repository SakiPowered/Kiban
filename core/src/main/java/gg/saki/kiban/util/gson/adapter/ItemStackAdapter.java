package gg.saki.kiban.util.gson.adapter;

import com.google.gson.JsonParseException;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import org.bukkit.inventory.ItemStack;

import java.io.IOException;
import java.util.Base64;

/**
 * @author ROH0N
 */
public class ItemStackAdapter extends TypeAdapter<ItemStack> {

    @Override
    public void write(JsonWriter out, ItemStack value) throws IOException {
        if (value == null || value.isEmpty()) {
            out.nullValue();
            return;
        }

        out.value(Base64.getEncoder().encodeToString(value.serializeAsBytes()));
    }

    @Override
    public ItemStack read(JsonReader in) throws IOException {
        if (in.peek() == JsonToken.NULL) {
            in.nextNull();
            return null;
        }

        try {
            return ItemStack.deserializeBytes(Base64.getDecoder().decode(in.nextString()));
        } catch (IllegalArgumentException e) {
            throw new JsonParseException("Invalid ItemStack data", e);
        }
    }
}
