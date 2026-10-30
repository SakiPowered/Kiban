package gg.saki.kiban.util.bukkit;

import lombok.experimental.UtilityClass;
import org.apache.commons.lang.WordUtils;
import org.bukkit.ChatColor;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@UtilityClass
public class PotionUtil {

    public final List<PotionEffectType> DEBUFFS = new ArrayList<>();

    public final long MAX_POTION_DURATION = TimeUnit.MINUTES.toMillis(8L);
    public final long MAX_POTION_DURATION_TICK = TimeUnit.MINUTES.toSeconds(8L) * 20L;

    private final Map<PotionEffectType, String> names = new HashMap<>();
    private final Map<String, PotionEffectType> namesToType = new HashMap<>();
    private final Map<PotionEffectType, ChatColor> colors = new HashMap<>();

    private void addDebuffs(String... effectNames) {
        for (String effectName : effectNames) {
            EffectType.resolve(effectName).ifPresent(type -> DEBUFFS.add(type.type()));
        }
    }

    private void putName(String effectName, String display) {
        EffectType.resolve(effectName).ifPresent(type -> names.put(type.type(), display));
    }

    private void putColor(String effectName, ChatColor color) {
        EffectType.resolve(effectName).ifPresent(type -> colors.put(type.type(), color));
    }

    static {
        addDebuffs("INSTANT_DAMAGE", "SLOWNESS", "HUNGER", "POISON", "WITHER", "WEAKNESS",
                "NAUSEA", "BLINDNESS", "MINING_FATIGUE");

        putName("INSTANT_HEALTH", "Healing");
        putName("INSTANT_DAMAGE", "Harming");
        putName("SLOWNESS", "Slowness");
        putName("JUMP_BOOST", "Jump Boost");
        putName("SPEED", "Speed");
        putName("HUNGER", "Hunger");
        putName("POISON", "Poison");
        putName("WITHER", "Wither");
        putName("WEAKNESS", "Weakness");
        putName("NAUSEA", "Nausea");
        putName("BLINDNESS", "Blindness");
        putName("SATURATION", "Saturation");
        putName("ABSORPTION", "Absorption");
        putName("REGENERATION", "Regeneration");
        putName("HASTE", "Haste");
        putName("MINING_FATIGUE", "Mining Fatigue");
        putName("NIGHT_VISION", "Night Vision");
        putName("INVISIBILITY", "Invisibility");
        putName("HEALTH_BOOST", "Health Boost");
        putName("STRENGTH", "Strength");
        putName("WATER_BREATHING", "Water Breathing");
        putName("FIRE_RESISTANCE", "Fire Resistance");
        putName("RESISTANCE", "Resistance");

        for (Map.Entry<PotionEffectType, String> entry : names.entrySet()) {
            PotionEffectType key = entry.getKey();
            String value = entry.getValue();

            String lowercase = value.toLowerCase();

            namesToType.put(lowercase.replace(" ", ""), key);
            namesToType.put(lowercase.replace(" ", "_"), key);
        }

        putColor("INSTANT_HEALTH", ChatColor.RED);
        putColor("INSTANT_DAMAGE", ChatColor.DARK_RED);
        putColor("SLOWNESS", ChatColor.GRAY);
        putColor("JUMP_BOOST", ChatColor.GREEN);
        putColor("SPEED", ChatColor.AQUA);
        putColor("HUNGER", ChatColor.DARK_GREEN);
        putColor("POISON", ChatColor.DARK_GREEN);
        putColor("WITHER", ChatColor.DARK_PURPLE);
        putColor("WEAKNESS", ChatColor.DARK_GRAY);
        putColor("NAUSEA", ChatColor.DARK_PURPLE);
        putColor("BLINDNESS", ChatColor.DARK_GRAY);
        putColor("SATURATION", ChatColor.RED);
        putColor("ABSORPTION", ChatColor.YELLOW);
        putColor("REGENERATION", ChatColor.LIGHT_PURPLE);
        putColor("HASTE", ChatColor.BLUE);
        putColor("MINING_FATIGUE", ChatColor.RED);
        putColor("NIGHT_VISION", ChatColor.DARK_BLUE);
        putColor("INVISIBILITY", ChatColor.GRAY);
        putColor("HEALTH_BOOST", ChatColor.RED);
        putColor("STRENGTH", ChatColor.RED);
        putColor("WATER_BREATHING", ChatColor.BLUE);
        putColor("FIRE_RESISTANCE", ChatColor.GOLD);
        putColor("RESISTANCE", ChatColor.GRAY);
    }

    public PotionEffectType getByName(String name) {
        return namesToType.get(name.toLowerCase());
    }

    public String getName(PotionEffectType type) {
        String name = names.get(type);
        if (name == null) {
            name = WordUtils.capitalizeFully(type.getName().toLowerCase().replace(" ", ""));
            names.put(type, name);
        }
        return name;
    }

    public ChatColor getColor(PotionEffectType type) {
        ChatColor color = colors.get(type);
        return color != null ? color : ChatColor.RED;
    }

    public String getDisplayName(PotionEffectType type) {
        ChatColor color = colors.get(type);
        return (color != null ? color : ChatColor.WHITE).toString() + getName(type);
    }

    public boolean isDebuff(PotionEffectType type) {
        return DEBUFFS.contains(type);
    }

}
