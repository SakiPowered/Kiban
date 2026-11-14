package gg.saki.kiban.util.gson.adapter;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import org.bukkit.util.BlockVector;
import org.bukkit.util.Vector;

import java.io.IOException;

/**
 * @author ROH0N
 */
public class VectorAdapter extends TypeAdapter<Vector> {

    @Override
    public void write(JsonWriter out, Vector value) throws IOException {
        if (value == null) {
            out.nullValue();
            return;
        }

        out.beginObject();

        out.name("x").value(value.getX());
        out.name("y").value(value.getY());
        out.name("z").value(value.getZ());

        if (value instanceof BlockVector) {
            out.name("block").value(true);
        }

        out.endObject();
    }

    @Override
    public Vector read(JsonReader in) throws IOException {
        if (in.peek() == JsonToken.NULL) {
            in.nextNull();
            return null;
        }

        in.beginObject();

        double x = 0, y = 0, z = 0;
        boolean block = false;

        while (in.hasNext()) {
            switch (in.nextName()) {
                case "x":
                    x = in.nextDouble();
                    break;
                case "y":
                    y = in.nextDouble();
                    break;
                case "z":
                    z = in.nextDouble();
                    break;
                case "block":
                    block = in.nextBoolean();
                    break;
                default:
                    in.skipValue();
                    break;
            }
        }

        in.endObject();

        return block ? new BlockVector(x, y, z) : new Vector(x, y, z);
    }
}
