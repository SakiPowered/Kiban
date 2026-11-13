package gg.saki.kiban.util.bukkit;

import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.format.NamedTextColor;
import org.apache.commons.lang.WordUtils;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * @author ROH0N
 */
@UtilityClass
public class PotionUtil {

    public final Set<PotionEffectType> DEBUFFS = new HashSet<>();

    public final long MAX_POTION_DURATION = TimeUnit.MINUTES.toMillis(8L);
    public final long MAX_POTION_DURATION_TICK = TimeUnit.MINUTES.toSeconds(8L) * 20L;

    private final Map<PotionEffectType, String> names = new HashMap<>();
    private final Map<String, PotionEffectType> namesToType = new HashMap<>();
    private final Map<PotionEffectType, NamedTextColor> colors = new HashMap<>();

    static {
        register("speed",                  "Speed",                  NamedTextColor.AQUA);
        register("slowness",               "Slowness",               NamedTextColor.GRAY,         true);
        register("haste",                  "Haste",                  NamedTextColor.YELLOW);
        register("mining_fatigue",         "Mining Fatigue",         NamedTextColor.DARK_GRAY,    true);
        register("strength",               "Strength",               NamedTextColor.RED);
        register("instant_health",         "Healing",                NamedTextColor.RED);
        register("instant_damage",         "Harming",                NamedTextColor.DARK_RED,     true);
        register("jump_boost",             "Jump Boost",             NamedTextColor.GREEN);
        register("nausea",                 "Nausea",                 NamedTextColor.DARK_PURPLE,  true);
        register("regeneration",           "Regeneration",           NamedTextColor.LIGHT_PURPLE);
        register("resistance",             "Resistance",             NamedTextColor.GRAY);
        register("fire_resistance",        "Fire Resistance",        NamedTextColor.GOLD);
        register("water_breathing",        "Water Breathing",        NamedTextColor.BLUE);
        register("invisibility",           "Invisibility",           NamedTextColor.GRAY);
        register("blindness",              "Blindness",              NamedTextColor.DARK_GRAY,    true);
        register("night_vision",           "Night Vision",           NamedTextColor.DARK_BLUE);
        register("hunger",                 "Hunger",                 NamedTextColor.DARK_GREEN,   true);
        register("weakness",               "Weakness",               NamedTextColor.DARK_GRAY,    true);
        register("poison",                 "Poison",                 NamedTextColor.DARK_GREEN,   true);
        register("wither",                 "Wither",                 NamedTextColor.DARK_GRAY,    true);
        register("health_boost",           "Health Boost",           NamedTextColor.RED);
        register("absorption",             "Absorption",             NamedTextColor.YELLOW);
        register("saturation",             "Saturation",             NamedTextColor.RED);
        register("glowing",                "Glowing",                NamedTextColor.YELLOW);
        register("levitation",             "Levitation",             NamedTextColor.WHITE,        true);
        register("luck",                   "Luck",                   NamedTextColor.GREEN);
        register("unluck",                 "Bad Luck",               NamedTextColor.DARK_GREEN,   true);
        register("slow_falling",           "Slow Falling",           NamedTextColor.WHITE);
        register("conduit_power",          "Conduit Power",          NamedTextColor.AQUA);
        register("dolphins_grace",         "Dolphin's Grace",        NamedTextColor.BLUE);
        register("bad_omen",               "Bad Omen",               NamedTextColor.DARK_GREEN,   true);
        register("hero_of_the_village",    "Hero of the Village",    NamedTextColor.GREEN);
        register("darkness",               "Darkness",               NamedTextColor.DARK_GRAY,    true);
        register("trial_omen",             "Trial Omen",             NamedTextColor.DARK_AQUA,    true);
        register("raid_omen",              "Raid Omen",              NamedTextColor.DARK_RED,     true);
        register("wind_charged",           "Wind Charged",           NamedTextColor.WHITE,        true);
        register("weaving",                "Weaving",                NamedTextColor.GRAY,         true);
        register("oozing",                 "Oozing",                 NamedTextColor.GREEN,        true);
        register("infested",               "Infested",               NamedTextColor.GRAY,         true);
        register("breath_of_the_nautilus", "Breath of the Nautilus", NamedTextColor.AQUA);
    }

    private void register(String id, String displayName, NamedTextColor color) {
        register(id, displayName, color, false);
    }

    private void register(String id, String displayName, NamedTextColor color, boolean debuff) {
        EffectType.resolve(id).ifPresent(type -> {
            PotionEffectType effect = type.type();
            String lowercase = displayName.toLowerCase(Locale.ROOT).replace("'", "");

            names.put(effect, displayName);
            colors.put(effect, color);

            namesToType.put(lowercase.replace(" ", ""), effect);
            namesToType.put(lowercase.replace(" ", "_"), effect);
            namesToType.put(effect.getKey().getKey(), effect);

            if (debuff) {
                DEBUFFS.add(effect);
            }
        });
    }

    public PotionEffectType getByName(String name) {
        PotionEffectType type = namesToType.get(name.toLowerCase(Locale.ROOT));

        if (type != null) {
            return type;
        }

        return EffectType.resolve(name).map(EffectType::type).orElse(null);
    }

    public String getName(PotionEffectType type) {
        return names.computeIfAbsent(type, key -> WordUtils.capitalizeFully(key.getKey().getKey().replace('_', ' ')));
    }

    public NamedTextColor getColor(PotionEffectType type) {
        return colors.getOrDefault(type, NamedTextColor.RED);
    }

    public String getDisplayName(PotionEffectType type) {
        return "<" + colors.getOrDefault(type, NamedTextColor.WHITE) + ">" + getName(type);
    }

    public boolean isDebuff(PotionEffectType type) {
        return DEBUFFS.contains(type);
    }
}
