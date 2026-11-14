package gg.saki.kiban.gson.adapter;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author ROH0N
 */
public class AtomicIntegerAdapter extends TypeAdapter<AtomicInteger> {

    @Override
    public void write(JsonWriter out, AtomicInteger value) throws IOException {
        if (value == null) {
            out.nullValue();
        } else {
            out.value(value.get());
        }
    }

    @Override
    public AtomicInteger read(JsonReader in) throws IOException {
        if (in.peek() == JsonToken.NULL) {
            in.nextNull();
            return null;
        }

        return new AtomicInteger(in.nextInt());
    }
}
