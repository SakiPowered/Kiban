package gg.saki.kiban.util.bukkit;

import lombok.experimental.UtilityClass;
import org.apache.commons.lang.WordUtils;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@UtilityClass
public class ColorUtil {

    private final Pattern HEX_SHORTHAND = Pattern.compile("[&§]#([0-9a-fA-F]{6})");
    private final Pattern HEX_EXPANDED = Pattern.compile("§x((?:§[0-9a-fA-F]){6})");
    private final Pattern MINI_HEX = Pattern.compile("<(?:#|colou?r:#)([0-9a-fA-F]{6})>", Pattern.CASE_INSENSITIVE);
    private final Pattern GRADIENT = Pattern.compile("<gradient:(#?[0-9a-fA-F]{6}(?::#?[0-9a-fA-F]{6})+)>", Pattern.CASE_INSENSITIVE);

    private final Map<ChatColor, DyeColor> colorToDyeColor = new HashMap<>();
    private final Map<DyeColor, ChatColor> dyeColorToColor = new HashMap<>();
    private final Map<ChatColor, String> colorToDisplayName = new HashMap<>();
    private final Map<DyeColor, String> dyeColorToDisplayName = new HashMap<>();

    static {
        colorToDyeColor.put(ChatColor.BLACK, DyeColor.BLACK);
        colorToDyeColor.put(ChatColor.DARK_BLUE, DyeColor.BLUE);
        colorToDyeColor.put(ChatColor.DARK_GREEN, DyeColor.GREEN);
        colorToDyeColor.put(ChatColor.DARK_AQUA, DyeColor.CYAN);
        colorToDyeColor.put(ChatColor.DARK_RED, DyeColor.RED);
        colorToDyeColor.put(ChatColor.DARK_PURPLE, DyeColor.PURPLE);
        colorToDyeColor.put(ChatColor.GOLD, DyeColor.ORANGE);
        colorToDyeColor.put(ChatColor.GRAY, DyeColor.LIGHT_GRAY);
        colorToDyeColor.put(ChatColor.DARK_GRAY, DyeColor.GRAY);
        colorToDyeColor.put(ChatColor.BLUE, DyeColor.BLUE);
        colorToDyeColor.put(ChatColor.GREEN, DyeColor.LIME);
        colorToDyeColor.put(ChatColor.AQUA, DyeColor.LIGHT_BLUE);
        colorToDyeColor.put(ChatColor.RED, DyeColor.RED);
        colorToDyeColor.put(ChatColor.LIGHT_PURPLE, DyeColor.PINK);
        colorToDyeColor.put(ChatColor.YELLOW, DyeColor.YELLOW);

        for (ChatColor color : ChatColor.values()) {

            if (colorToDyeColor.containsKey(color)) {
                dyeColorToColor.put(colorToDyeColor.get(color), color);
            }

            colorToDisplayName.put(color, WordUtils.capitalizeFully(color.name().toLowerCase().replace("_", " ")));
        }

        for (DyeColor color : DyeColor.values()) {
            dyeColorToDisplayName.put(color, WordUtils.capitalizeFully(color.name().toLowerCase().replace("_", " ")));
        }
    }

    public String getName(ChatColor color) {
        return colorToDisplayName.get(color);
    }

    public String getName(DyeColor color) {
        return dyeColorToDisplayName.get(color);
    }

    public DyeColor getDyeColor(ChatColor color) {
        DyeColor dyeColor = colorToDyeColor.get(color);
        return (dyeColor != null) ? dyeColor : DyeColor.WHITE;
    }

    public ChatColor getChatColor(DyeColor color) {
        ChatColor chatColor = dyeColorToColor.get(color);
        return (chatColor != null) ? chatColor : ChatColor.WHITE;
    }

    public byte getWoolColor(ChatColor color) {
        DyeColor dyeColor = colorToDyeColor.get(color);
        return (dyeColor != null ? dyeColor : DyeColor.WHITE).getWoolData();
    }

    public ChatColor getChatColorByChar(char charValue) {
        ChatColor chatColor = ChatColor.getByChar(charValue);
        return (chatColor != null) ? chatColor : ChatColor.WHITE;
    }

    private final String COLOR_CODES = "0123456789abcdef";

    public ChatColor getFirstChatColor(String text) {
        if (text == null) {
            return ChatColor.WHITE;
        }

        for (int i = 0; i < text.length() - 1; i++) {
            char c = text.charAt(i);
            if (c != ChatColor.COLOR_CHAR && c != '&') {
                continue;
            }

            char code = Character.toLowerCase(text.charAt(i + 1));
            if (COLOR_CODES.indexOf(code) > -1) {
                ChatColor color = ChatColor.getByChar(code);
                if (color != null) {
                    return color;
                }
            }
        }

        return ChatColor.WHITE;
    }

    public DyeColor getDyeColor(String colorString) {
        int[] rgb = extractRgb(colorString);
        if (rgb != null) {
            return getNearestDyeColor(rgb[0], rgb[1], rgb[2]);
        }
        return getDyeColor(getFirstChatColor(colorString));
    }

    public DyeColor getNearestDyeColor(int r, int g, int b) {
        DyeColor nearest = DyeColor.WHITE;
        long best = Long.MAX_VALUE;

        for (DyeColor dye : DyeColor.values()) {
            org.bukkit.Color color = dye.getColor();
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

    public ChatColor getChatColorByIndex(int index) {
        return ChatColor.values()[index];
    }

}
