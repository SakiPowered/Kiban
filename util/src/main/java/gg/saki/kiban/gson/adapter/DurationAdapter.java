package gg.saki.kiban.gson.adapter;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import gg.saki.kiban.util.TimeUtil;

import java.io.IOException;
import java.time.Duration;

/**
 * @author ROH0N
 */
public class DurationAdapter extends TypeAdapter<Duration> {

    @Override
    public void write(JsonWriter out, Duration value) throws IOException {
        if (value == null) {
            out.nullValue();
            return;
        }

        out.value(value.toMillis());
    }

    @Override
    public Duration read(JsonReader in) throws IOException {
        if (in.peek() == JsonToken.NULL) {
            in.nextNull();
            return null;
        }

        if (in.peek() == JsonToken.NUMBER) {
            return Duration.ofMillis(in.nextLong());
        }

        String value = in.nextString();

        return value.startsWith("P") ? Duration.parse(value) : Duration.ofMillis(TimeUtil.parseTime(value));
    }
}
