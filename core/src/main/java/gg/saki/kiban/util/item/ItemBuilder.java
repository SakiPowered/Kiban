package gg.saki.kiban.util.item;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.util.Pair;
import gg.saki.kiban.util.bukkit.ChatUtil;
import gg.saki.kiban.util.bukkit.ColorUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.*;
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

        this.editMeta(it -> {
            try {
                ItemMeta.class.getMethod("displayName", Component.class).invoke(it, name);
            } catch (Exception ex) {
                it.setDisplayName(LEGACY.serialize(name));
            }
        });
        return this;
    }

    public ItemBuilder data(int data) {
        return this.data((short) data);
    }

    public ItemBuilder data(byte data) {
        return this.data((short) data);
    }

    public ItemBuilder data(short data) {
        this.item.setDurability(data);
        return this;
    }

    public ItemBuilder wool(DyeColor color) {
        return colored(color, "WOOL");
    }

    public ItemBuilder stainedGlassPane(DyeColor color) {
        return colored(color, "STAINED_GLASS_PANE");
    }

    public ItemBuilder stainedGlass(DyeColor color) {
        return colored(color, "STAINED_GLASS");
    }

    public ItemBuilder carpet(DyeColor color) {
        return colored(color, "CARPET");
    }

    public ItemBuilder bed(DyeColor color) {
        return colored(color, "BED");
    }

    public ItemBuilder terracotta(DyeColor color) {
        return colored(color, "TERRACOTTA");
    }

    public ItemBuilder concrete(DyeColor color) {
        return colored(color, "CONCRETE");
    }

    public ItemBuilder dye(DyeColor color) {
        return colored(color, "DYE");
    }

    public ItemBuilder dye(String colorString) {
        return dye(ColorUtil.getDyeColor(colorString));
    }

    private ItemBuilder colored(DyeColor color, String suffix) {
        ItemType.resolve(color.name() + "_" + suffix).ifPresent(type -> {
            this.item.setType(type.material());
            if (type.data() != 0) {
                this.item.setDurability(type.data());
            }
        });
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

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.builder()
            .character(ChatColor.COLOR_CHAR)
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

    private static boolean loreComponentsWarned = false;

    public ItemBuilder loreComponents(List<Component> lore) {
        List<Component> lines = lore.stream()
                .map(line -> line.decoration(TextDecoration.ITALIC, false))
                .collect(Collectors.toList());

        this.editMeta(meta -> {
            try {
                ItemMeta.class.getMethod("lore", List.class).invoke(meta, lines);
            } catch (Exception ex) {
                Throwable cause = (ex instanceof java.lang.reflect.InvocationTargetException && ex.getCause() != null)
                        ? ex.getCause() : ex;
                if (!loreComponentsWarned) {
                    loreComponentsWarned = true;
                    Bukkit.getLogger().warning("[Kiban] Component lore unavailable, falling back to legacy "
                            + "(icons and keybinds won't render). Cause: " + cause);
                }
                meta.setLore(lines.stream()
                        .map(LEGACY::serialize)
                        .collect(Collectors.toList()));
            }
        });
        return this;
    }

    @SuppressWarnings("unchecked")
    private List<Component> currentLore() {
        ItemMeta meta = this.item.getItemMeta();
        if (meta == null) {
            return new ArrayList<>();
        }

        try {
            List<Component> lore = (List<Component>) ItemMeta.class.getMethod("lore").invoke(meta);
            return lore == null ? new ArrayList<>() : new ArrayList<>(lore);
        } catch (Exception ex) {
            List<String> legacy = meta.getLore();
            return legacy == null ? new ArrayList<>() : legacy.stream()
                    .map(LEGACY::deserialize)
                    .collect(Collectors.toCollection(ArrayList::new));
        }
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
            ItemMeta meta = item.getItemMeta();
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
