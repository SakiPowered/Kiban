package gg.saki.kiban.entity.animation.gson;

import com.google.gson.*;
import gg.saki.kiban.entity.animation.EntityAnimation;
import gg.saki.kiban.entity.animation.EntityAnimationRegistry;

import java.lang.reflect.Type;

public class EntityAnimationAdapter implements JsonSerializer<EntityAnimation>, JsonDeserializer<EntityAnimation> {

    @Override
    public JsonElement serialize(EntityAnimation src, Type typeOfSrc, JsonSerializationContext context) {
        return new JsonPrimitive(src.getName());
    }

    @Override
    public EntityAnimation deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        String name = json.getAsString();
        EntityAnimation animation = EntityAnimationRegistry.getAnimationByName(name);

        if (animation == null) {
            throw new JsonParseException("EntityAnimation not found: " + name);
        }

        return animation;
    }
}
