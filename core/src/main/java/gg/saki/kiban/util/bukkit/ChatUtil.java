package gg.saki.kiban.util.bukkit;

import lombok.experimental.UtilityClass;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ObjectComponent;
import net.kyori.adventure.text.flattener.ComponentFlattener;
import net.kyori.adventure.text.object.ObjectContents;
import net.kyori.adventure.text.object.PlayerHeadObjectContents;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.minimessage.tag.standard.StandardTags;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

import java.awt.Color;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@UtilityClass
public class ChatUtil {

    private final TagResolver SAFE_TAGS = TagResolver.resolver(
            StandardTags.color(),
            StandardTags.decorations(),
            StandardTags.gradient(),
            StandardTags.rainbow(),
            StandardTags.transition(),
            StandardTags.pride(),
            StandardTags.shadowColor(),
            StandardTags.font(),
            StandardTags.keybind(),
            StandardTags.translatable(),
            StandardTags.translatableFallback(),
            StandardTags.newline(),
            StandardTags.reset(),
            StandardTags.sprite(),
            StandardTags.sequentialHead(),
            TagResolver.resolver("skull", (args, context) -> Tag.selfClosingInserting(skull(
                    args.popOr("<skull> needs a registered name or a base64 texture").value(),
                    !args.hasNext() || Boolean.parseBoolean(args.pop().value())
            )))
    );

    private final Map<String, String> SKULLS =
            new ConcurrentHashMap<>();

    private final TagResolver GLYPH_TAGS =
            OraxenGlyphs.resolver();

    private final MiniMessage MINI = MiniMessage.builder()
            .tags(
                    GLYPH_TAGS == null
                            ? SAFE_TAGS
                            : TagResolver.resolver(
                            SAFE_TAGS,
                            GLYPH_TAGS
                    )
            )
            .build();

    private final ComponentFlattener FLATTENER =
            ComponentFlattener.basic().toBuilder()
                    .mapper(ObjectComponent.class, object -> "")
                    .build();

    private final LegacyComponentSerializer LEGACY =
            LegacyComponentSerializer.builder()
                    .character(ChatColor.COLOR_CHAR)
                    .hexColors()
                    .useUnusualXRepeatedCharacterHexFormat()
                    .flattener(FLATTENER)
                    .build();

    private final PlainTextComponentSerializer PLAIN =
            PlainTextComponentSerializer.builder()
                    .flattener(FLATTENER)
                    .build();

    public Component translate(String text) {

        if (text == null) {
            return Component.empty();
        }

        return MINI.deserialize(text);
    }

    public void send(CommandSender sender, String text) {
        if (sender instanceof Audience) {
            ((Audience) sender).sendMessage(translate(text));
            return;
        }

        sender.sendMessage(legacy(text));
    }

    public void registerSkull(String name, String base64) {
        SKULLS.put(name.toLowerCase(), base64);
    }

    public Component skull(String texture, boolean hat) {
        String base64 = SKULLS.getOrDefault(texture.toLowerCase(), texture);

        return Component.object(ObjectContents.playerHead()
                .profileProperty(PlayerHeadObjectContents.property("textures", base64))
                .hat(hat)
                .build());
    }

    public String legacy(String text) {
        return LEGACY.serialize(translate(text));
    }

    public String json(String text) {
        return GsonComponentSerializer.gson().serialize(translate(text));
    }

    public String plain(String text) {
        return PLAIN.serialize(translate(text));
    }

    public String escape(String text) {
        return text == null ? "" : MINI.escapeTags(text);
    }

    public String gradient(
            String text,
            Color from,
            Color to,
            boolean bold
    ) {

        String tags = "<gradient:" + hex(from) + ":" + hex(to) + ">" + (bold ? "<b>" : "");

        return tags + escape(text) + (bold ? "</b>" : "") + "</gradient>";
    }

    public String gradient(
            String text,
            Color from,
            Color to
    ) {

        return gradient(
                text,
                from,
                to,
                false
        );
    }

    public String rainbow(
            String text,
            float phase,
            boolean bold
    ) {

        int miniPhase = Math.round(phase * 10f);

        String tags = (miniPhase == 0 ? "<rainbow>" : "<rainbow:" + miniPhase + ">") + (bold ? "<b>" : "");

        return tags + escape(text) + (bold ? "</b>" : "") + "</rainbow>";
    }

    public String rainbow(String text) {

        return rainbow(
                text,
                0f,
                false
        );
    }

    private String hex(Color color) {
        return String.format("#%06x", color.getRGB() & 0xFFFFFF);
    }
}
