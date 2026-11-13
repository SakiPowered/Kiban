package gg.saki.kiban.util.gson.adapter;

import com.google.gson.JsonParseException;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;

import java.io.IOException;
import java.util.Locale;
import java.util.function.Supplier;

/**
 * @author ROH0N
 */
public class RegistryAdapter<T extends Keyed> extends TypeAdapter<T> {

    private final Supplier<Registry<T>> registry;

    public RegistryAdapter(Supplier<Registry<T>> registry) {
        this.registry = registry;
    }

    @Override
    public void write(JsonWriter out, T value) throws IOException {
        if (value == null) {
            out.nullValue();
            return;
        }

        out.value(value.getKey().toString());
    }

    @Override
    public T read(JsonReader in) throws IOException {
        if (in.peek() == JsonToken.NULL) {
            in.nextNull();
            return null;
        }

        String value = in.nextString();
        NamespacedKey key = NamespacedKey.fromString(value.toLowerCase(Locale.ROOT));
        T entry = key == null ? null : this.registry.get().get(key);

        if (entry == null) {
            throw new JsonParseException("Unknown registry entry " + value);
        }

        return entry;
    }
}
