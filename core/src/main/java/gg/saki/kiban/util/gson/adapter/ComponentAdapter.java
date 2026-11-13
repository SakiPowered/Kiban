package gg.saki.kiban.util.gson.adapter;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;

import java.io.IOException;

/**
 * @author ROH0N
 */
public class ComponentAdapter extends TypeAdapter<Component> {

    private final MiniMessage MINI = MiniMessage.miniMessage();

    @Override
    public void write(JsonWriter out, Component value) throws IOException {
        if (value == null) {
            out.nullValue();
            return;
        }

        out.value(MINI.serialize(value));
    }

    @Override
    public Component read(JsonReader in) throws IOException {
        if (in.peek() == JsonToken.NULL) {
            in.nextNull();
            return null;
        }

        return MINI.deserialize(in.nextString());
    }
}
