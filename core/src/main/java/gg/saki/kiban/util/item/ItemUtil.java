package gg.saki.kiban.util.item;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.util.Pair;
import lombok.experimental.UtilityClass;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * @author ROH0N
 */
@UtilityClass
public class ItemUtil {

    private final Map<String, ItemStack> customItems = new HashMap<>();
    private final Map<String, Supplier<ItemStack>> customItemBuilders = new HashMap<>();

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

        Material material = Material.matchMaterial(name.trim().replace(' ', '_'));

        return material == null ? null : new ItemStack(material);
    }

    public String getName(ItemStack item) {
        return Kiban.getAI().getNmsAI().getName(item);
    }

    public boolean isSword(ItemStack item) {
        return item != null && Tag.ITEMS_SWORDS.isTagged(item.getType());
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

        keys.addAll(customItemBuilders.keySet());

        return keys;
    }

}
