package gg.saki.kiban.util.bukkit;

import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;

@UtilityClass
public class OraxenGlyphs {

    private final String[] GLYPH_TAG_CLASSES = {
            "io.th0rgal.oraxen.glyphs.GlyphTag",
            "io.th0rgal.oraxen.font.GlyphTag"
    };

    public TagResolver resolver() {
        if (Bukkit.getPluginManager().getPlugin("Oraxen") == null) {
            return null;
        }

        for (String className : GLYPH_TAG_CLASSES) {
            try {
                Object resolver = Class.forName(className).getField("RESOLVER").get(null);
                if (resolver instanceof TagResolver) {
                    return (TagResolver) resolver;
                }
            } catch (ClassNotFoundException | NoSuchFieldException ignored) {
            } catch (Throwable ignored) {
                return null;
            }
        }

        return null;
    }
}
