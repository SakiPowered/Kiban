package gg.saki.kiban.util.gson.adapter;

import com.google.gson.*;
import org.bukkit.Bukkit;
import org.bukkit.World;

import java.lang.reflect.Type;


public class WorldJsonAdapter implements JsonSerializer<World>, JsonDeserializer<World> {

    @Override
    public JsonElement serialize(World src, Type type, JsonSerializationContext ctx) {
        return new JsonPrimitive(src.getName());
    }

    @Override
    public World deserialize(JsonElement json, Type type, JsonDeserializationContext ctx) throws JsonParseException {
        World world = Bukkit.getWorld(json.getAsString());

        if (world == null) throw new JsonParseException("World not found: " + json.getAsString());

        return world;
    }

}