package gg.saki.kiban.util.bukkit;

import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

@UtilityClass
public final class Adventure {

    private final LegacyComponentSerializer serializer = LegacyComponentSerializer
            .builder()
            .build();

    public TextComponent deserialize(String text) {
        return serializer.deserialize(text);
    }
}
