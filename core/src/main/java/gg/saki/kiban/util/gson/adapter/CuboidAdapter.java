package gg.saki.kiban.util.gson.adapter;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import gg.saki.kiban.util.cuboid.Cuboid;
import org.bukkit.Bukkit;
import org.bukkit.World;

import java.io.IOException;

/**
 * @author ROH0N
 */
public class CuboidAdapter extends TypeAdapter<Cuboid> {

    @Override
    public void write(JsonWriter out, Cuboid value) throws IOException {
        if (value == null) {
            out.nullValue();
            return;
        }

        out.beginObject();

        out.name("world").value(value.getWorld() != null ? value.getWorld().getName() : null);
        out.name("x1").value(value.getX1());
        out.name("y1").value(value.getY1());
        out.name("z1").value(value.getZ1());
        out.name("x2").value(value.getX2());
        out.name("y2").value(value.getY2());
        out.name("z2").value(value.getZ2());

        out.endObject();
    }

    @Override
    public Cuboid read(JsonReader in) throws IOException {
        if (in.peek() == JsonToken.NULL) {
            in.nextNull();
            return null;
        }

        in.beginObject();

        String worldName = null;
        int x1 = 0, y1 = 0, z1 = 0;
        int x2 = 0, y2 = 0, z2 = 0;

        while (in.hasNext()) {
            switch (in.nextName()) {
                case "world":
                    if (in.peek() == JsonToken.NULL) {
                        in.nextNull();
                    } else {
                        worldName = in.nextString();
                    }
                    break;
                case "x1":
                    x1 = in.nextInt();
                    break;
                case "y1":
                    y1 = in.nextInt();
                    break;
                case "z1":
                    z1 = in.nextInt();
                    break;
                case "x2":
                    x2 = in.nextInt();
                    break;
                case "y2":
                    y2 = in.nextInt();
                    break;
                case "z2":
                    z2 = in.nextInt();
                    break;
                default:
                    in.skipValue();
                    break;
            }
        }

        in.endObject();

        World world = worldName != null ? Bukkit.getWorld(worldName) : null;

        return new Cuboid(world, Math.min(x1, x2), Math.min(y1, y2), Math.min(z1, z2), Math.max(x1, x2), Math.max(y1, y2), Math.max(z1, z2));
    }
}
