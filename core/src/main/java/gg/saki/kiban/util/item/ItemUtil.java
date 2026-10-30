package gg.saki.kiban.util.item;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.util.NumberUtil;
import gg.saki.kiban.util.Pair;
import gg.saki.kiban.util.bukkit.LegacyMaterials;
import lombok.experimental.UtilityClass;
import org.apache.commons.io.IOUtils;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

@UtilityClass
public class ItemUtil {

    private final Map<String, Item> itemsByName = new HashMap<>();
    private final Map<String, ItemStack> customItems = new HashMap<>();
    private final Map<String, Supplier<ItemStack>> customItemBuilders = new HashMap<>();

    public void init() {
        try {
            List<String> lines = IOUtils.readLines(Kiban.class.getClassLoader().getResourceAsStream("items.csv"), StandardCharsets.UTF_8);
            for (String line : lines) {
                if (line.isEmpty()) {
                    continue;
                }

                if (line.charAt(0) == '#') {
                    continue;
                }

                Pair<String, Item> pair = Kiban.getAI().getNmsAI().loadItem(line);
                itemsByName.put(pair.getFirst(), pair.getSecond());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void register(ItemStack item, String name) {
        customItems.put(name.toLowerCase(), item);
    }

    public void register(Supplier<ItemStack> builder, String name) {
        customItemBuilders.put(name.toLowerCase(), builder);
    }

    public void unregister(String name) {
        customItems.remove(name.toLowerCase());
    }

    public ItemStack getByName(String name) {
        String lowercase = name.toLowerCase();

        if (customItems.containsKey(lowercase)) {
            return customItems.get(lowercase);
        }

        if (customItemBuilders.containsKey(lowercase)) {
            Supplier<ItemStack> builder = customItemBuilders.get(lowercase);
            return builder != null ? builder.get() : null;
        }

        String input = name.replace(" ", "");

        if (NumberUtil.isInteger(input)) {
            try {
                Material legacy = LegacyMaterials.fromLegacy(Integer.parseInt(input), (short) 0);
                if (legacy != null) return new ItemStack(legacy);
            } catch (Throwable ignored) {
            }
        }

        if (input.contains(":")) {
            String[] split = input.split(":");
            String key = split[0].toLowerCase();
            short data;
            try {
                data = Short.parseShort(split[1]);
            } catch (NumberFormatException e) {
                data = 0;
            }

            if (itemsByName.containsKey(key)) {
                return new ItemStack(itemsByName.get(key).getMaterial(), 1, data);
            }

            if (NumberUtil.isInteger(split[0])) {
                try {
                    Material legacy = LegacyMaterials.fromLegacy(Integer.parseInt(split[0]), data);
                    if (legacy != null) return new ItemStack(legacy, 1, data);
                } catch (Throwable ignored) {
                }
            }
        }

        Item item = itemsByName.get(input.toLowerCase());
        if (item != null) {
            return item.toItemStack();
        }

        try {
            Material direct = Material.matchMaterial(input);
            if (direct != null) {
                return new ItemStack(direct);
            }
        } catch (Throwable ignored) {
        }

        return null;
    }

    public String getName(ItemStack item) {
        return Kiban.getAI().getNmsAI().getName(item);
    }

    private boolean isType(Material type, String... candidates) {
        return ItemType.first(candidates).map(it -> it.material() == type).orElse(false);
    }

    public boolean isSword(ItemStack item) {
        Material type = item.getType();
        return isType(type, "WOODEN_SWORD", "WOOD_SWORD")
                || type == Material.STONE_SWORD
                || type == Material.IRON_SWORD
                || isType(type, "GOLDEN_SWORD", "GOLD_SWORD")
                || type == Material.DIAMOND_SWORD;
    }

    public ItemStack setSkullTexture(ItemStack itemStack, String texture) {
        return Kiban.getAI().getNmsAI().setSkullTexture(itemStack, texture);
    }

    @SafeVarargs
    public ItemStack setMetadata(ItemStack item, Pair<String, Object>... pair) {
        return Kiban.getAI().getNmsAI().setItemMetadata(item, pair);
    }

    public <T> T getMetadata(ItemStack item, String key, Class<T> clazz) {
        return Kiban.getAI().getNmsAI().getItemMetadata(item, key, clazz);
    }

    public boolean hasMetadata(ItemStack item, String key) {
        return Kiban.getAI().getNmsAI().hasItemMetadata(item, key);
    }

    public Set<String> getNames() {
        Set<String> keys = new HashSet<>(customItems.keySet());
        keys.addAll(itemsByName.keySet());
        return keys;
    }

}
