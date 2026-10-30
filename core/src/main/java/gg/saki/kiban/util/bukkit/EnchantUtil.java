package gg.saki.kiban.util.bukkit;

import lombok.experimental.UtilityClass;
import org.apache.commons.lang.WordUtils;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.enchantments.EnchantmentTarget;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@UtilityClass
public class EnchantUtil {

    private final HashMap<Enchantment, String[]> aliases = new HashMap<>();
    private final HashMap<String, Enchantment> enchantsByName = new HashMap<>();
    private final HashMap<EnchantmentTarget, String> enchantTargets = new HashMap<>();
    private final HashMap<ItemStack, EnchantmentTarget> enchantTargetsByItem = new HashMap<>();
    private final HashMap<String, EnchantmentTarget> enchantTargetsByName = new HashMap<>();

    static {
        register("LURE",                 "Lure");
        register("LUCK_OF_THE_SEA",      "Luck", "luckofthesea");

        register("THORNS",               "Thorns");
        register("RESPIRATION",          "Respiration", "oxygen");
        register("AQUA_AFFINITY",        "Aqua Affinity", "aquaaffinity", "waterworker");

        register("KNOCKBACK",            "Knockback");
        register("EFFICIENCY",           "Efficiency", "digspeed");
        register("UNBREAKING",           "Unbreaking", "durability");
        register("SILK_TOUCH",           "Silk Touch", "silktouch");
        register("FIRE_ASPECT",          "Fire Aspect", "fireaspect");

        register("FLAME",                "Flame");
        register("POWER",                "Power");
        register("INFINITY",             "Infinity");
        register("PUNCH",                "Punch");

        register("LOOTING",              "Looting");
        register("FORTUNE",              "Fortune");

        register("SHARPNESS",            "Sharpness");
        register("SMITE",                "Smite");
        register("BANE_OF_ARTHROPODS",   "Bane of Arthropods", "baneofarthropods");

        register("FIRE_PROTECTION",      "Fire Protection", "fireprotection");
        register("FEATHER_FALLING",      "Feather Falling", "featherfalling");
        register("BLAST_PROTECTION",     "Blast Protection", "blastprotection");
        register("PROJECTILE_PROTECTION", "Projectile Protection", "projectileprotection");
        register("PROTECTION",           "Protection", "protection");
        register("DEPTH_STRIDER",        "Depth Strider", "depthstrider");

        enchantTargets.put(EnchantmentTarget.ALL,           "All");
        enchantTargets.put(EnchantmentTarget.ARMOR,         "Armor");
        enchantTargets.put(EnchantmentTarget.ARMOR_HEAD,    "Helmet");
        enchantTargets.put(EnchantmentTarget.ARMOR_TORSO,   "Chestplate");
        enchantTargets.put(EnchantmentTarget.ARMOR_LEGS,    "Leggings");
        enchantTargets.put(EnchantmentTarget.ARMOR_FEET,    "Boots");
        enchantTargets.put(EnchantmentTarget.WEAPON,        "Sword");
        enchantTargets.put(EnchantmentTarget.TOOL,          "Tools");
        enchantTargets.put(EnchantmentTarget.BOW,           "Bow");
        enchantTargets.put(EnchantmentTarget.FISHING_ROD,   "Fishing Rod");

        for (Map.Entry<EnchantmentTarget, String> entry : enchantTargets.entrySet()) {
            enchantTargetsByName.put(entry.getValue().toLowerCase(Locale.ROOT), entry.getKey());
        }
    }

    private void register(String enchantName, String... aliasArray) {
        EnchantType.resolve(enchantName)
                .ifPresent(type -> register(type.enchantment(), aliasArray));
    }

    private void register(Enchantment enchantment, String... aliasArray) {
        if (enchantment == null) return;
        aliases.put(enchantment, aliasArray);
        for (String alias : aliasArray) {
            enchantsByName.put(alias.toLowerCase(Locale.ROOT), enchantment);
        }
        String name = safeName(enchantment);
        if (name != null) {
            enchantsByName.put(name.toLowerCase(Locale.ROOT), enchantment);
        }
    }

    public String getName(EnchantmentTarget target) {
        String targetName = enchantTargets.get(target);
        return targetName != null ? targetName : target.name();
    }

    public String getName(Enchantment enchantment) {
        String[] enchantmentAliases = aliases.get(enchantment);

        if (enchantmentAliases != null && enchantmentAliases.length > 0) {
            return enchantmentAliases[0];
        }

        String resolved = safeName(enchantment);
        String pretty = resolved == null
                ? enchantment.toString()
                : WordUtils.capitalizeFully(resolved.toLowerCase(Locale.ROOT).replace("_", " "));
        enchantmentAliases = new String[]{pretty};
        aliases.put(enchantment, enchantmentAliases);

        return enchantmentAliases[0];
    }

    public void addEnchant(Enchantment enchantment, String displayName, String... aliases) {
        String[] combinedAliases = new String[aliases.length + 1];
        combinedAliases[0] = displayName;
        System.arraycopy(aliases, 0, combinedAliases, 1, aliases.length);

        EnchantUtil.aliases.put(enchantment, combinedAliases);
        for (String alias : combinedAliases) {
            enchantsByName.put(alias.toLowerCase(Locale.ROOT), enchantment);
        }
        String name = safeName(enchantment);
        if (name != null) {
            enchantsByName.put(name.toLowerCase(Locale.ROOT), enchantment);
        }
    }

    public Enchantment getByName(String name) {
        return enchantsByName.get(name.toLowerCase(Locale.ROOT));
    }

    public String[] getAliasesByEnchant(Enchantment enchantment) {
        String[] enchantmentAliases = aliases.get(enchantment);
        return enchantmentAliases != null ? enchantmentAliases : new String[0];
    }

    public EnchantmentTarget getTargetByName(String name) {
        return enchantTargetsByName.get(name.toLowerCase(Locale.ROOT));
    }

    private String safeName(Enchantment enchantment) {
        return enchantment.getKey().getKey();
    }
}
