package gg.saki.kiban.util.gson.adapter;

import com.google.gson.JsonParseException;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import org.bukkit.Color;

import java.io.IOException;

/**
 * @author ROH0N
 */
public class ColorAdapter extends TypeAdapter<Color> {

    @Override
    public void write(JsonWriter out, Color value) throws IOException {
        if (value == null) {
            out.nullValue();
            return;
        }

        out.value(value.getAlpha() == 255
                ? String.format("#%06X", value.asRGB())
                : String.format("#%08X", value.asARGB()));
    }

    @Override
    public Color read(JsonReader in) throws IOException {
        if (in.peek() == JsonToken.NULL) {
            in.nextNull();
            return null;
        }

        String hex = in.nextString().replace("#", "");

        try {
            return hex.length() == 8
                    ? Color.fromARGB((int) Long.parseLong(hex, 16))
                    : Color.fromRGB(Integer.parseInt(hex, 16));
        } catch (IllegalArgumentException e) {
            throw new JsonParseException("Invalid color #" + hex, e);
        }
    }
}
