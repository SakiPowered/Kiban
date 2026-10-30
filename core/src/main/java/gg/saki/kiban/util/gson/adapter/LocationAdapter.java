package gg.saki.kiban.util.gson.adapter;

import com.google.gson.*;
import gg.saki.kiban.Kiban;
import org.bukkit.Location;
import org.bukkit.World;

import java.lang.reflect.Type;

public class LocationAdapter implements JsonDeserializer<Location>, JsonSerializer<Location> {

    @Override
    public JsonElement serialize(Location src, Type typeOfSrc, JsonSerializationContext context) {
        return (toJson(src));
    }

    @Override
    public Location deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        return (fromJson(json));
    }

    public static JsonObject toJson(Location location) {
        if (location == null) {
            return (null);
        }

        JsonObject jsonObject = new JsonObject();

        if (location.getWorld() != null) {
            jsonObject.addProperty("world", location.getWorld().getName());
        } else {
            jsonObject.addProperty("world", (String) null);
        }
        jsonObject.addProperty("x", location.getX());
        jsonObject.addProperty("y", location.getY());
        jsonObject.addProperty("z", location.getZ());
        jsonObject.addProperty("yaw", location.getYaw());
        jsonObject.addProperty("pitch", location.getPitch());

        return (jsonObject);
    }

    public static Location fromJson(JsonElement jsonElement) {
        if (jsonElement == null || !jsonElement.isJsonObject()) {
            return (null);
        }

        JsonObject jsonObject = jsonElement.getAsJsonObject();

        String worldName = jsonObject.has("world") && !jsonObject.get("world").isJsonNull()
                ? jsonObject.get("world").getAsString()
                : null;

        World world = null;

        if (worldName != null) {
            world = Kiban.getInstance().getServer().getWorld(worldName);

            if (world == null) {
                throw new JsonParseException("World not loaded: " + worldName);
            }
        }

        double x = jsonObject.get("x").getAsDouble();
        double y = jsonObject.get("y").getAsDouble();
        double z = jsonObject.get("z").getAsDouble();
        float yaw = jsonObject.get("yaw").getAsFloat();
        float pitch = jsonObject.get("pitch").getAsFloat();

        return (new Location(world, x, y, z, yaw, pitch));
    }

}
