package gg.saki.kiban.entity.animation.gson;

import com.google.gson.JsonParseException;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.entity.EntityModule;
import gg.saki.kiban.entity.animation.EntityAnimation;

import java.io.IOException;

/**
 * @author ROH0N
 */
public class EntityAnimationAdapter extends TypeAdapter<EntityAnimation> {

    @Override
    public void write(JsonWriter out, EntityAnimation value) throws IOException {
        if (value == null) {
            out.nullValue();
            return;
        }

        out.value(value.getName());
    }

    @Override
    public EntityAnimation read(JsonReader in) throws IOException {
        if (in.peek() == JsonToken.NULL) {
            in.nextNull();
            return null;
        }

        String name = in.nextString();
        EntityAnimation animation = Kiban.getInstance().getModule(EntityModule.class).getAnimationByName(name);

        if (animation == null) {
            throw new JsonParseException("EntityAnimation not found: " + name);
        }

        return animation;
    }
}
