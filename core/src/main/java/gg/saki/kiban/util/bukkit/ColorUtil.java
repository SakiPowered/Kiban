package gg.saki.kiban.util.bukkit;

import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.legacy.LegacyFormat;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.apache.commons.lang.WordUtils;
import org.bukkit.Color;
import org.bukkit.DyeColor;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author ROH0N
 */
@UtilityClass
public class ColorUtil {

    public final char COLOR_CHAR = LegacyComponentSerializer.SECTION_CHAR;

    private final String LEGACY_CODES = "0123456789abcdefklmnor";

    private final Pattern HEX_SHORTHAND = Pattern.compile("[&§]#([0-9a-fA-F]{6})");
    private final Pattern HEX_EXPANDED = Pattern.compile("§x((?:§[0-9a-fA-F]){6})");
    private final Pattern MINI_HEX = Pattern.compile("<(?:#|colou?r:#)([0-9a-fA-F]{6})>", Pattern.CASE_INSENSITIVE);
    private final Pattern GRADIENT = Pattern.compile("<gradient:(#?[0-9a-fA-F]{6}(?::#?[0-9a-fA-F]{6})+)>", Pattern.CASE_INSENSITIVE);

    private final Map<NamedTextColor, DyeColor> colorToDyeColor = new HashMap<>();
    private final Map<DyeColor, NamedTextColor> dyeColorToColor = new HashMap<>();
    private final Map<NamedTextColor, String> colorToDisplayName = new HashMap<>();
    private final Map<DyeColor, String> dyeColorToDisplayName = new HashMap<>();

    static {
        colorToDyeColor.put(NamedTextColor.BLACK,        DyeColor.BLACK);
        colorToDyeColor.put(NamedTextColor.DARK_BLUE,    DyeColor.BLUE);
        colorToDyeColor.put(NamedTextColor.DARK_GREEN,   DyeColor.GREEN);
        colorToDyeColor.put(NamedTextColor.DARK_AQUA,    DyeColor.CYAN);
        colorToDyeColor.put(NamedTextColor.DARK_RED,     DyeColor.RED);
        colorToDyeColor.put(NamedTextColor.DARK_PURPLE,  DyeColor.PURPLE);
        colorToDyeColor.put(NamedTextColor.GOLD,         DyeColor.ORANGE);
        colorToDyeColor.put(NamedTextColor.GRAY,         DyeColor.LIGHT_GRAY);
        colorToDyeColor.put(NamedTextColor.DARK_GRAY,    DyeColor.GRAY);
        colorToDyeColor.put(NamedTextColor.BLUE,         DyeColor.BLUE);
        colorToDyeColor.put(NamedTextColor.GREEN,        DyeColor.LIME);
        colorToDyeColor.put(NamedTextColor.AQUA,         DyeColor.LIGHT_BLUE);
        colorToDyeColor.put(NamedTextColor.RED,          DyeColor.RED);
        colorToDyeColor.put(NamedTextColor.LIGHT_PURPLE, DyeColor.PINK);
        colorToDyeColor.put(NamedTextColor.YELLOW,       DyeColor.YELLOW);

        for (NamedTextColor color : NamedTextColor.NAMES.values()) {
            if (colorToDyeColor.containsKey(color)) {
                dyeColorToColor.put(colorToDyeColor.get(color), color);
            }

            colorToDisplayName.put(color, WordUtils.capitalizeFully(color.toString().replace("_", " ")));
        }

        for (DyeColor color : DyeColor.values()) {
            dyeColorToDisplayName.put(color, WordUtils.capitalizeFully(color.name().toLowerCase().replace("_", " ")));
        }
    }

    public String getName(NamedTextColor color) {
        return colorToDisplayName.get(color);
    }

    public String getName(DyeColor color) {
        return dyeColorToDisplayName.get(color);
    }

    public DyeColor getDyeColor(NamedTextColor color) {
        DyeColor dyeColor = colorToDyeColor.get(color);

        return (dyeColor != null) ? dyeColor : DyeColor.WHITE;
    }

    public NamedTextColor getTextColor(DyeColor color) {
        NamedTextColor textColor = dyeColorToColor.get(color);

        return (textColor != null) ? textColor : NamedTextColor.WHITE;
    }

    public NamedTextColor getTextColorByChar(char charValue) {
        LegacyFormat format = LegacyComponentSerializer.parseChar(charValue);

        return format != null && format.color() instanceof NamedTextColor ? (NamedTextColor) format.color() : NamedTextColor.WHITE;
    }

    public NamedTextColor getFirstTextColor(String text) {
        if (text == null) {
            return null;
        }

        for (int i = 0; i < text.length() - 1; i++) {
            char c = text.charAt(i);

            if (c != COLOR_CHAR && c != '&') {
                continue;
            }

            LegacyFormat format = LegacyComponentSerializer.parseChar(text.charAt(i + 1));

            if (format != null && format.color() instanceof NamedTextColor) {
                return (NamedTextColor) format.color();
            }
        }

        return null;
    }

    public String getLegacyCodeByIndex(int index) {
        return String.valueOf(COLOR_CHAR) + LEGACY_CODES.charAt(index);
    }

    public String legacy(NamedTextColor color) {
        return LegacyComponentSerializer.legacySection().serialize(Component.text(" ", color)).replace(" ", "");
    }

    public String translateAmpersand(String text) {
        return text == null ? null : LegacyComponentSerializer.legacySection().serialize(LegacyComponentSerializer.legacyAmpersand().deserialize(text));
    }

    public String stripColor(String text) {
        return text == null ? null : PlainTextComponentSerializer.plainText().serialize(LegacyComponentSerializer.legacySection().deserialize(text));
    }

    public DyeColor getDyeColor(String colorString) {
        int[] rgb = extractRgb(colorString);

        if (rgb != null) {
            return getNearestDyeColor(rgb[0], rgb[1], rgb[2]);
        }

        return getDyeColor(getFirstTextColor(colorString));
    }

    public DyeColor getNearestDyeColor(int r, int g, int b) {
        DyeColor nearest = DyeColor.WHITE;
        long best = Long.MAX_VALUE;

        for (DyeColor dye : DyeColor.values()) {
            Color color = dye.getColor();
            long dr = r - color.getRed();
            long dg = g - color.getGreen();
            long db = b - color.getBlue();
            long distance = dr * dr + dg * dg + db * db;

            if (distance < best) {
                best = distance;
                nearest = dye;
            }
        }

        return nearest;
    }

    public DyeColor getNearestDyeColor(String hex) {
        int[] rgb = toRgb(hex.replace("#", "").replace("&", "").replace("§", ""));

        return rgb == null ? DyeColor.WHITE : getNearestDyeColor(rgb[0], rgb[1], rgb[2]);
    }

    private int[] extractRgb(String text) {
        if (text == null) {
            return null;
        }

        Matcher gradient = GRADIENT.matcher(text);

        if (gradient.find()) {
            int[] averaged = averageHexStops(gradient.group(1));

            if (averaged != null) {
                return averaged;
            }
        }

        Matcher miniHex = MINI_HEX.matcher(text);

        if (miniHex.find()) {
            return toRgb(miniHex.group(1));
        }

        Matcher shorthand = HEX_SHORTHAND.matcher(text);

        if (shorthand.find()) {
            return toRgb(shorthand.group(1));
        }

        Matcher expanded = HEX_EXPANDED.matcher(text);

        if (expanded.find()) {
            return toRgb(expanded.group(1).replace("§", ""));
        }

        return null;
    }

    private int[] averageHexStops(String stops) {
        long r = 0, g = 0, b = 0;
        int count = 0;

        for (String stop : stops.split(":")) {
            int[] rgb = toRgb(stop.replace("#", ""));

            if (rgb != null) {
                r += rgb[0];
                g += rgb[1];
                b += rgb[2];
                count++;
            }
        }

        return count == 0 ? null : new int[]{(int) (r / count), (int) (g / count), (int) (b / count)};
    }

    private int[] toRgb(String hex) {
        if (hex == null || hex.length() != 6) {
            return null;
        }

        try {
            int value = Integer.parseInt(hex, 16);

            return new int[]{(value >> 16) & 0xFF, (value >> 8) & 0xFF, value & 0xFF};
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public double convertColorValue(double value) {
        double toReturn = value;

        if (toReturn <= 0.0) {
            toReturn = -1.0;
        }

        return toReturn / 255.0;
    }
}
