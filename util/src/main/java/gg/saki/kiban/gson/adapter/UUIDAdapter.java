package gg.saki.kiban.gson.adapter;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * @author ROH0N
 */
public class UUIDAdapter extends TypeAdapter<UUID> {

    private final Pattern REGEX = Pattern.compile("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})");

    @Override
    public void write(JsonWriter out, UUID value) throws IOException {
        if (value == null) {
            out.nullValue();
            return;
        }

        out.value(value.toString());
    }

    @Override
    public UUID read(JsonReader in) throws IOException {
        if (in.peek() == JsonToken.NULL) {
            in.nextNull();
            return null;
        }

        String json = in.nextString();

        if (json.length() == 36) {
            try {
                return UUID.fromString(json);
            } catch (IllegalArgumentException ignored) {
            }
        }

        String formatted = this.REGEX.matcher(json).replaceFirst("$1-$2-$3-$4-$5");

        return UUID.fromString(formatted);
    }
}
