package gg.saki.kiban.util.item;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.util.Pair;
import gg.saki.kiban.util.bukkit.ChatUtil;
import gg.saki.kiban.util.bukkit.ColorUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.FireworkEffect;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkEffectMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * @author ROH0N
 */
public class ItemBuilder {

    private final ItemStack item;
    private String texture = null;
    private final List<Pair<String, Object>> metadata = new ArrayList<>();

    public ItemBuilder(ItemStack item) {
        this.item = item;
    }

    private ItemBuilder(Material material, int amount) {
        this(new ItemStack(material, amount < 1 ? 1 : amount));
    }

    private ItemBuilder(ItemType type, int amount) {
        this(type.stack(amount));
    }

    public ItemBuilder name(String displayName) {
        Component name = ChatUtil.translate(displayName).decoration(TextDecoration.ITALIC, false);

        this.editMeta(it -> it.setDisplayName(ChatUtil.itemLegacy(name)));
        return this;
    }

    public ItemBuilder wool(DyeColor color) {
        return this.colored(color, "WOOL");
    }

    public ItemBuilder stainedGlassPane(DyeColor color) {
        return this.colored(color, "STAINED_GLASS_PANE");
    }

    public ItemBuilder stainedGlass(DyeColor color) {
        return this.colored(color, "STAINED_GLASS");
    }

    public ItemBuilder carpet(DyeColor color) {
        return this.colored(color, "CARPET");
    }

    public ItemBuilder bed(DyeColor color) {
        return this.colored(color, "BED");
    }

    public ItemBuilder terracotta(DyeColor color) {
        return this.colored(color, "TERRACOTTA");
    }

    public ItemBuilder concrete(DyeColor color) {
        return this.colored(color, "CONCRETE");
    }

    public ItemBuilder dye(DyeColor color) {
        return this.colored(color, "DYE");
    }

    public ItemBuilder dye(String colorString) {
        return this.dye(ColorUtil.getDyeColor(colorString));
    }

    private ItemBuilder colored(DyeColor color, String suffix) {
        ItemType.resolve(color.name() + "_" + suffix).ifPresent(type -> this.item.setType(type.material()));
        return this;
    }

    public ItemBuilder lore(String... lore) {
        return this.lore(Arrays.asList(lore), true);
    }

    public ItemBuilder lore(String[] lore, boolean translate) {
        return this.lore(Arrays.asList(lore), translate);
    }

    public ItemBuilder lore(Collection<String> lore) {
        return this.lore(lore, true);
    }

    public ItemBuilder lore(Collection<String> lore, boolean translate) {
        return this.loreComponents(lore.stream()
                .map(line -> line(line, translate))
                .collect(Collectors.toList()));
    }

    private static Component line(String text, boolean translate) {
        return translate ? ChatUtil.translate(text) : Component.text(text == null ? "" : text);
    }

    public ItemBuilder loreComponents(List<Component> lore) {
        List<Component> lines = lore.stream()
                .map(line -> line.decoration(TextDecoration.ITALIC, false))
                .collect(Collectors.toList());

        List<String> legacy = lines.stream().map(ChatUtil::itemLegacy).collect(Collectors.toList());

        this.editMeta(meta -> meta.setLore(legacy));
        return this;
    }

    private List<Component> currentLore() {
        ItemMeta meta = this.item.getItemMeta();

        List<String> lore = meta == null ? null : meta.getLore();

        return lore == null ? new ArrayList<>() : lore.stream().map(ChatUtil::fromLegacy).collect(Collectors.toCollection(ArrayList::new));
    }

    public ItemBuilder loreWithComponents(Collection<String> lines, List<Component> extra) {
        List<Component> lore = lines.stream()
                .map(ChatUtil::translate)
                .collect(Collectors.toCollection(ArrayList::new));

        lore.addAll(extra);

        return this.loreComponents(lore);
    }

    public static Component legacyLine(String text) {
        return ChatUtil.translate(text).decoration(TextDecoration.ITALIC, false);
    }

    public ItemBuilder addToLore(ArrayList<String> lore) {
        return this.addToLore(lore, true);
    }

    public ItemBuilder addToLore(ArrayList<String> lore, boolean translate) {
        List<Component> lines = this.currentLore();
        lore.forEach(line -> lines.add(line(line, translate)));
        return this.loreComponents(lines);
    }

    public ItemBuilder setLoreLine(int index, String text) {
        List<Component> lines = this.currentLore();

        if (index >= lines.size()) {
            return this;
        }


        lines.set(index, ChatUtil.translate(text));

        return this.loreComponents(lines);
    }

    public ItemBuilder amount(int amount) {
        this.item.setAmount(amount);
        return this;
    }

    public ItemBuilder enchant(Enchantment enchantment, int level) {
        this.item.addUnsafeEnchantment(enchantment, level);
        return this;
    }

    public ItemBuilder removeEnchant(Enchantment enchantment) {
        this.item.removeEnchantment(enchantment);
        return this;
    }

    public ItemBuilder color(Color color) {
        this.editMeta(it -> {
            if (!(it instanceof LeatherArmorMeta)) {
                throw new UnsupportedOperationException("Cannot set color of a non-leather armor item.");
            }

            ((LeatherArmorMeta) it).setColor(color);
        });

        return this;
    }

    public ItemBuilder unbreakable(boolean unbreakable) {
        this.editMeta(it -> it.setUnbreakable(unbreakable));
        return this;
    }

    public ItemBuilder owner(String owner) {
        this.editMeta(it -> {
            if (!(it instanceof SkullMeta)) {
                throw new UnsupportedOperationException("Cannot set owner of a non-skull item.");
            }

            ((SkullMeta) it).setOwner(owner);
        });
        return this;
    }

    public ItemBuilder texture(String texture) {
        if (!(this.item.getItemMeta() instanceof SkullMeta)) {
            throw new UnsupportedOperationException("Cannot set owner of a non-skull item.");
        }

        this.texture = texture;
        return this;
    }

    @SafeVarargs
    public final ItemBuilder metadata(Pair<String, Object>... pairs) {
        this.metadata.addAll(Arrays.asList(pairs));
        return this;
    }

    public ItemBuilder flags(ItemFlag... flags) {
        this.editMeta(it -> {
            it.addItemFlags(flags);
        });
        return this;
    }

    public ItemBuilder setFireworkColor(Color color) {
        this.editMeta(it -> {
            if (!(it instanceof FireworkEffectMeta)) {
                throw new UnsupportedOperationException("Cannot set color of a non-firework item.");
            }

            ((FireworkEffectMeta) it).setEffect(FireworkEffect.builder().withColor(color).build());
        });
        return this;
    }

    public ItemBuilder glow() {
        ItemStack glowed = Kiban.getAI().getNmsAI().applyGlowEffect(this.item);

        if (glowed != null && glowed != this.item) {
            this.item.setItemMeta(glowed.getItemMeta());
            return this;
        }

        Enchantment glow = Kiban.getAI().getGlowEnchantment();

        if (glow == null) {
            this.enchant(Enchantment.UNBREAKING, 10);
            this.flags(ItemFlag.HIDE_ENCHANTS);
        } else {
            ItemMeta meta = this.item.getItemMeta();
            meta.addEnchant(glow, 1, true);
            this.item.setItemMeta(meta);
        }

        return this;
    }

    private void editMeta(Consumer<ItemMeta> metaConsumer) {
        ItemMeta itemMeta = this.item.getItemMeta();

        if (itemMeta == null) {
            itemMeta = Bukkit.getItemFactory().getItemMeta(this.item.getType());
        }

        if (itemMeta == null) {
            return;
        }

        metaConsumer.accept(itemMeta);

        this.item.setItemMeta(itemMeta);
    }

    @SuppressWarnings("unchecked")
    public ItemStack build() {
        ItemStack toReturn = this.item.clone();

        if (!this.metadata.isEmpty()) {
            toReturn = ItemUtil.setMetadata(toReturn, this.metadata.toArray(new Pair[0]));
        }

        if (this.texture != null) {
            toReturn = ItemUtil.setSkullTexture(toReturn, this.texture);
        }

        return toReturn;
    }

    public static ItemBuilder of(Material material) {
        return new ItemBuilder(material, 1);
    }

    public static ItemBuilder of(Material material, int amount) {
        return new ItemBuilder(material, amount);
    }

    public static ItemBuilder of(String id) {
        return of(id, 1);
    }

    public static ItemBuilder of(String id, int amount) {
        return new ItemBuilder(ItemType.of(id), amount);
    }

    public static ItemBuilder of(ItemType type) {
        return new ItemBuilder(type, 1);
    }

    public static ItemBuilder of(ItemType type, int amount) {
        return new ItemBuilder(type, amount);
    }

    public static ItemBuilder copyOf(ItemBuilder builder) {
        return new ItemBuilder(builder.build());
    }

    public static ItemBuilder copyOf(ItemStack item) {
        return new ItemBuilder(item);
    }
}
