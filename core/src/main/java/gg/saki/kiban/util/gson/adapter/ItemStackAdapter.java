package gg.saki.kiban.util.gson.adapter;

import com.google.gson.*;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Type;
import java.util.Base64;

public class ItemStackAdapter implements JsonDeserializer<ItemStack>, JsonSerializer<ItemStack> {

    @Override
    public JsonElement serialize(ItemStack src, Type typeOfSrc, JsonSerializationContext context) {
        if (src == null || src.isEmpty()){
            return JsonNull.INSTANCE;
        }

        return new JsonPrimitive(Base64.getEncoder().encodeToString(src.serializeAsBytes()));
    }

    @Override
    public ItemStack deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        if (json == null || !json.isJsonPrimitive()){
            return null;
        }

        try {
            return ItemStack.deserializeBytes(Base64.getDecoder().decode(json.getAsString()));
        } catch (IllegalArgumentException e) {
            throw new JsonParseException("Invalid ItemStack data", e);
        }
    }
}
