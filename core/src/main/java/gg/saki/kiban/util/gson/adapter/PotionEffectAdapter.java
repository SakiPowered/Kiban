package gg.saki.kiban.util.gson.adapter;

import com.google.gson.JsonParseException;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import gg.saki.kiban.util.bukkit.EffectType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.io.IOException;

/**
 * @author ROH0N
 */
public class PotionEffectAdapter extends TypeAdapter<PotionEffect> {

    @Override
    public void write(JsonWriter out, PotionEffect value) throws IOException {
        if (value == null) {
            out.nullValue();
            return;
        }

        out.beginObject();

        out.name("type").value(value.getType().getKey().toString());
        out.name("duration").value(value.getDuration());
        out.name("amplifier").value(value.getAmplifier());
        out.name("ambient").value(value.isAmbient());
        out.name("particles").value(value.hasParticles());
        out.name("icon").value(value.hasIcon());

        if (value.getHiddenPotionEffect() != null) {
            out.name("hidden");
            this.write(out, value.getHiddenPotionEffect());
        }

        out.endObject();
    }

    @Override
    public PotionEffect read(JsonReader in) throws IOException {
        if (in.peek() == JsonToken.NULL) {
            in.nextNull();
            return null;
        }

        in.beginObject();

        PotionEffectType type = null;
        int duration = PotionEffect.INFINITE_DURATION;
        int amplifier = 0;
        boolean ambient = false;
        boolean particles = true;
        Boolean icon = null;
        PotionEffect hidden = null;

        while (in.hasNext()) {
            switch (in.nextName()) {
                case "type":
                    String id = in.nextString();
                    type = EffectType.resolve(id)
                            .map(EffectType::type)
                            .orElseThrow(() -> new JsonParseException("Unknown potion effect " + id));
                    break;
                case "duration":
                    duration = in.nextInt();
                    break;
                case "amplifier":
                    amplifier = in.nextInt();
                    break;
                case "ambient":
                    ambient = in.nextBoolean();
                    break;
                case "particles":
                    particles = in.nextBoolean();
                    break;
                case "icon":
                    icon = in.nextBoolean();
                    break;
                case "hidden":
                    hidden = this.read(in);
                    break;
                default:
                    in.skipValue();
                    break;
            }
        }

        in.endObject();

        if (type == null) {
            throw new JsonParseException("Potion effect is missing its type");
        }

        return new PotionEffect(type, duration, amplifier, ambient, particles, icon != null ? icon : particles, hidden);
    }
}
