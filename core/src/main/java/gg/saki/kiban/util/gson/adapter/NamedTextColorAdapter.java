package gg.saki.kiban.util.gson.adapter;

import com.google.gson.JsonParseException;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import net.kyori.adventure.text.format.NamedTextColor;

import java.io.IOException;
import java.util.Locale;

/**
 * @author ROH0N
 */
public class NamedTextColorAdapter extends TypeAdapter<NamedTextColor> {

    @Override
    public void write(JsonWriter out, NamedTextColor value) throws IOException {
        if (value == null) {
            out.nullValue();
            return;
        }

        out.value(value.toString().toUpperCase(Locale.ROOT));
    }

    @Override
    public NamedTextColor read(JsonReader in) throws IOException {
        if (in.peek() == JsonToken.NULL) {
            in.nextNull();
            return null;
        }

        String name = in.nextString();
        NamedTextColor color = NamedTextColor.NAMES.value(name.toLowerCase(Locale.ROOT));

        if (color == null) {
            throw new JsonParseException("Unknown color " + name);
        }

        return color;
    }
}
