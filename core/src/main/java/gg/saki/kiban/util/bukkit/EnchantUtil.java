package gg.saki.kiban.util.bukkit;

import lombok.experimental.UtilityClass;
import org.apache.commons.lang.WordUtils;
import org.bukkit.enchantments.Enchantment;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * @author ROH0N
 */
@UtilityClass
public class EnchantUtil {

    private final Map<Enchantment, String[]> aliases = new HashMap<>();
    private final Map<String, Enchantment> enchantsByName = new HashMap<>();

    static {
        register("protection",            "Protection", "prot");
        register("fire_protection",       "Fire Protection");
        register("feather_falling",       "Feather Falling");
        register("blast_protection",      "Blast Protection");
        register("projectile_protection", "Projectile Protection");
        register("respiration",           "Respiration");
        register("aqua_affinity",         "Aqua Affinity");
        register("thorns",                "Thorns");
        register("depth_strider",         "Depth Strider");
        register("frost_walker",          "Frost Walker");
        register("soul_speed",            "Soul Speed");
        register("swift_sneak",           "Swift Sneak");
        register("binding_curse",         "Curse of Binding", "binding");

        register("sharpness",             "Sharpness", "sharp");
        register("smite",                 "Smite");
        register("bane_of_arthropods",    "Bane of Arthropods", "bane");
        register("knockback",             "Knockback", "kb");
        register("fire_aspect",           "Fire Aspect");
        register("looting",               "Looting");
        register("sweeping_edge",         "Sweeping Edge", "sweeping");

        register("efficiency",            "Efficiency", "eff");
        register("silk_touch",            "Silk Touch");
        register("unbreaking",            "Unbreaking", "unb");
        register("fortune",               "Fortune");

        register("power",                 "Power");
        register("punch",                 "Punch");
        register("flame",                 "Flame");
        register("infinity",              "Infinity");

        register("luck_of_the_sea",       "Luck of the Sea", "luck");
        register("lure",                  "Lure");

        register("loyalty",               "Loyalty");
        register("impaling",              "Impaling");
        register("riptide",               "Riptide");
        register("channeling",            "Channeling");

        register("multishot",             "Multishot");
        register("quick_charge",          "Quick Charge");
        register("piercing",              "Piercing");

        register("density",               "Density");
        register("breach",                "Breach");
        register("wind_burst",            "Wind Burst");

        register("lunge",                 "Lunge");

        register("mending",               "Mending");
        register("vanishing_curse",       "Curse of Vanishing", "vanishing");
    }

    private void register(String id, String displayName, String... extraAliases) {
        EnchantType.resolve(id).ifPresent(type -> addEnchant(type.enchantment(), displayName, extraAliases));
    }

    public void addEnchant(Enchantment enchantment, String displayName, String... extraAliases) {
        Set<String> names = new LinkedHashSet<>();

        names.add(displayName);
        names.add(displayName.replace(" ", ""));
        names.addAll(Arrays.asList(extraAliases));

        String[] combined = names.toArray(String[]::new);

        aliases.put(enchantment, combined);

        for (String alias : combined) {
            enchantsByName.put(alias.toLowerCase(Locale.ROOT), enchantment);
        }

        enchantsByName.put(enchantment.getKey().getKey(), enchantment);
        enchantsByName.put(enchantment.getKey().toString(), enchantment);
    }

    public String getName(Enchantment enchantment) {
        String[] enchantmentAliases = aliases.get(enchantment);

        if (enchantmentAliases != null && enchantmentAliases.length > 0) {
            return enchantmentAliases[0];
        }

        String pretty = WordUtils.capitalizeFully(enchantment.getKey().getKey().replace('_', ' '));

        aliases.put(enchantment, new String[]{pretty});

        return pretty;
    }

    public Enchantment getByName(String name) {
        Enchantment enchantment = enchantsByName.get(name.toLowerCase(Locale.ROOT));

        if (enchantment != null) {
            return enchantment;
        }

        return EnchantType.resolve(name).map(EnchantType::enchantment).orElse(null);
    }

    public String[] getAliasesByEnchant(Enchantment enchantment) {
        String[] enchantmentAliases = aliases.get(enchantment);

        return enchantmentAliases != null ? enchantmentAliases : new String[]{getName(enchantment)};
    }
}
