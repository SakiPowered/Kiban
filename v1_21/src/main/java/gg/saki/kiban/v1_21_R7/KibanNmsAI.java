package gg.saki.kiban.v1_21_R7;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import gg.saki.kiban.util.Pair;
import gg.saki.kiban.util.ai.NmsAI;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.commons.lang.WordUtils;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Field;
import java.util.Optional;
import java.util.UUID;

public class KibanNmsAI implements NmsAI {

    public static final Field CONTAINER_COUNTER_FIELD;

    static {
        Field counter = null;
        for (String name : new String[]{"containerCounter", "containerMenu_counter"}) {
            try {
                counter = ServerPlayer.class.getDeclaredField(name);
                counter.setAccessible(true);
                break;
            } catch (NoSuchFieldException ignored) {
            }
        }
        CONTAINER_COUNTER_FIELD = counter;
    }

    @Override
    public int getLatency(org.bukkit.entity.Player player) {
        return player.getPing();
    }

    @Override
    public int getProtocolVersion(org.bukkit.entity.Player player) {
        return 768;
    }


    @Override
    public org.bukkit.entity.Player loadOfflinePlayerData(UUID uuid, String username) {
        MinecraftServer server = MinecraftServer.getServer();
        ServerLevel level = server.overworld();

        org.bukkit.OfflinePlayer offline = org.bukkit.Bukkit.getOfflinePlayer(uuid);
        return offline.getPlayer();
    }

    @Override
    public String getName(ItemStack item) {
        net.minecraft.world.item.ItemStack nms = CraftBridge.asNMSCopy(item);
        String name = nms.getHoverName().getString();

        if (name.contains(".")) {
            return WordUtils.capitalize(name.toLowerCase().replace("_", " "));
        }

        return name;
    }

    @Override
    public String getInventoryName(org.bukkit.inventory.Inventory inventory) {
        return inventory.getType().getDefaultTitle();
    }

    @Override
    public int getWorldData(World world, int x, int y, int z) {
        BlockState state = CraftBridge.handle(world).getBlockState(new BlockPos(x, y, z));
        return net.minecraft.world.level.block.Block.getId(state);
    }

    @Override
    public String getSkullTexture(ItemStack item) {
        try {
            net.minecraft.world.item.ItemStack nmsStack = asHandle(item);
            if (nmsStack == null) return null;

            ResolvableProfile profile = nmsStack.get(DataComponents.PROFILE);
            if (profile == null) return null;

            PropertyMap properties = profile.partialProfile().properties();
            return properties.get("textures").stream()
                    .map(Property::value)
                    .findFirst()
                    .orElse(null);
        } catch (Throwable t) {
            return null;
        }
    }

    @Override
    public ItemStack setSkullTexture(ItemStack item, String texture) {
        net.minecraft.world.item.ItemStack copy = CraftBridge.asNMSCopy(item);

        UUID id = UUID.randomUUID();
        GameProfile gameProfile = new GameProfile(id, id.toString().substring(0, 16));
        gameProfile.properties().put("textures", new Property("textures", texture));

        copy.set(DataComponents.PROFILE, ResolvableProfile.createResolved(gameProfile));
        return CraftBridge.asBukkitCopy(copy);
    }

    @Override
    public boolean isActive(Entity entity) {
        try {
            return org.spigotmc.ActivationRange.checkIfActive(CraftBridge.handle(entity));
        } catch (Throwable t) {
            return true;
        }
    }

    @Override
    public boolean isMobSpawner(Entity entity) {
        try {
            java.lang.reflect.Method m = entity.getClass().getMethod("getEntitySpawnReason");
            Object reason = m.invoke(entity);
            return reason != null && "SPAWNER".equals(reason.toString());
        } catch (NoSuchMethodException ignored) {
        } catch (Throwable ignored) {
        }
        return false;
    }

    @Override
    public void setMobSpawner(Entity entity, boolean spawner) {
    }

    @Override
    public int getWindowId(org.bukkit.entity.Player player) {
        ServerPlayer handle = CraftBridge.handle(player);
        return handle.containerMenu != null ? handle.containerMenu.containerId : 0;
    }

    @Override
    public int getContainerCounter(org.bukkit.entity.Player player) {
        if (CONTAINER_COUNTER_FIELD == null) return 0;
        try {
            return CONTAINER_COUNTER_FIELD.getInt(CraftBridge.handle(player));
        } catch (IllegalAccessException e) {
            return 0;
        }
    }

    @Override
    public void openInventory(org.bukkit.entity.Player player, org.bukkit.inventory.Inventory inventory, boolean fireEvent) {
        player.openInventory(inventory);
    }

    @Override
    public void updateInventory(org.bukkit.entity.Player player) {
        ServerPlayer handle = CraftBridge.handle(player);
        if (handle.containerMenu != null) {
            handle.initMenu(handle.containerMenu);
        }
    }

    @Override
    public void updateInventoryWithoutEvent(org.bukkit.entity.Player player, org.bukkit.inventory.Inventory inventory) {
        player.openInventory(inventory);
    }

    @Override
    public void enderTeleportTo(org.bukkit.entity.Player entity, org.bukkit.entity.Player target) {
        entity.teleport(target);
    }

    @Override
    public void breakBlock(org.bukkit.entity.Player player, int x, int y, int z) {
        ServerPlayer handle = CraftBridge.handle(player);
        handle.gameMode.destroyBlock(new BlockPos(x, y, z));
    }

    @Override
    public void setBlockInNativeWorld(World world, int x, int y, int z, int blockId, int data, boolean applyPhysics) {
        ServerLevel level = CraftBridge.handle(world);
        BlockState state = net.minecraft.world.level.block.Block.stateById(blockId);
        level.setBlock(new BlockPos(x, y, z), state, applyPhysics ? 3 : 2);
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T getItemMetadata(ItemStack item, String key, Class<T> clazz) {
        net.minecraft.world.item.ItemStack nmsStack = asHandle(item);
        if (nmsStack == null) return null;

        CustomData data = nmsStack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return null;

        CompoundTag tag = data.copyTag();
        if (!tag.contains(key)) return null;

        Object value;
        if (clazz == Integer.class || clazz == int.class) {
            value = tag.getInt(key).orElse(0);
        } else if (clazz == Long.class || clazz == long.class) {
            value = tag.getLong(key).orElse(0L);
        } else if (clazz == Byte.class || clazz == byte.class) {
            value = tag.getByte(key).orElse((byte) 0);
        } else if (clazz == Short.class || clazz == short.class) {
            value = tag.getShort(key).orElse((short) 0);
        } else if (clazz == Float.class || clazz == float.class) {
            value = tag.getFloat(key).orElse(0f);
        } else if (clazz == Double.class || clazz == double.class) {
            value = tag.getDouble(key).orElse(0d);
        } else if (clazz == String.class) {
            value = tag.getString(key).orElse("");
        } else if (clazz == Boolean.class || clazz == boolean.class) {
            value = tag.getBoolean(key).orElse(false);
        } else if (clazz == int[].class) {
            value = tag.getIntArray(key).orElse(new int[0]);
        } else if (clazz == byte[].class) {
            value = tag.getByteArray(key).orElse(new byte[0]);
        } else {
            throw new IllegalArgumentException("Invalid type!");
        }

        return (T) value;
    }

    @Override
    public boolean hasItemMetadata(ItemStack item, String key) {
        net.minecraft.world.item.ItemStack nmsStack = asHandle(item);
        if (nmsStack == null) return false;

        CustomData data = nmsStack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return false;
        return data.copyTag().contains(key);
    }

    @SafeVarargs
    @Override
    public final ItemStack setItemMetadata(ItemStack item, Pair<String, Object>... pair) {
        ItemStack stack = item;
        if (!CraftBridge.isCraftItemStack(stack)) {
            stack = CraftBridge.asCraftCopy(item);
        }

        net.minecraft.world.item.ItemStack handle = asHandle(stack);
        if (handle == null) return stack;

        CustomData existing = handle.get(DataComponents.CUSTOM_DATA);
        CompoundTag tag = existing != null ? existing.copyTag() : new CompoundTag();

        for (Pair<String, Object> entry : pair) {
            String key = entry.getFirst();
            Object value = entry.getSecond();

            if (value instanceof Integer) {
                tag.putInt(key, (Integer) value);
            } else if (value instanceof Long) {
                tag.putLong(key, (Long) value);
            } else if (value instanceof Byte) {
                tag.putByte(key, (Byte) value);
            } else if (value instanceof Short) {
                tag.putShort(key, (Short) value);
            } else if (value instanceof Float) {
                tag.putFloat(key, (Float) value);
            } else if (value instanceof Double) {
                tag.putDouble(key, (Double) value);
            } else if (value instanceof String) {
                tag.putString(key, (String) value);
            } else if (value instanceof Boolean) {
                tag.putBoolean(key, (Boolean) value);
            } else if (value instanceof int[]) {
                tag.putIntArray(key, (int[]) value);
            } else if (value instanceof byte[]) {
                tag.putByteArray(key, (byte[]) value);
            }
        }

        handle.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return stack;
    }

    private net.minecraft.world.item.ItemStack asHandle(ItemStack item) {
        if (CraftBridge.isCraftItemStack(item)) {
            return CraftBridge.itemHandle(item);
        }
        return CraftBridge.asNMSCopy(item);
    }

    @Override
    public int rebindActiveInventory(org.bukkit.entity.Player player, org.bukkit.inventory.Inventory inventory, java.util.List<ItemStack> contents) {
        ServerPlayer handle = CraftBridge.handle(player);

        org.bukkit.inventory.InventoryView view = player.getOpenInventory();
        if (view != null && inventory.equals(view.getTopInventory()) && handle.containerMenu != null) {
            handle.initMenu(handle.containerMenu);
            return handle.containerMenu.containerId;
        }

        player.openInventory(inventory);
        return handle.containerMenu != null ? handle.containerMenu.containerId : 0;
    }

    @Override
    public void applyTeamStyling(org.bukkit.scoreboard.Team team, String prefix, String suffix) {
        if (prefix != null) {
            try { team.setPrefix(prefix); } catch (Throwable ignored) {}
        }
        if (suffix != null) {
            try { team.setSuffix(suffix); } catch (Throwable ignored) {}
        }

        org.bukkit.ChatColor leading = leadingChatColor(prefix);
        if (leading != null) {
            try {
                team.setColor(leading);
            } catch (Throwable ignored) {
            }
        }

        Object namedColor = leadingNamedColor(prefix);
        if (namedColor != null) {
            try {
                Class<?> namedTextColorClass = Class.forName("net.kyori.adventure.text.format.NamedTextColor");
                team.getClass().getMethod("color", namedTextColorClass).invoke(team, namedColor);
            } catch (Throwable ignored) {
            }
        }
    }

    private static boolean HIDE_NUMBERS_WARNED = false;

    @Override
    public void hideScoreNumbers(org.bukkit.scoreboard.Objective objective) {
        if (objective == null) {
            return;
        }

        try {
            Class<?> numberFormatClass = Class.forName("io.papermc.paper.scoreboard.numbers.NumberFormat");
            Object blank = numberFormatClass.getMethod("blank").invoke(null);
            objective.getClass().getMethod("numberFormat", numberFormatClass).invoke(objective, blank);
            return;
        } catch (Throwable paperMiss) {
        }

        try {
            java.lang.reflect.Method getHandle = objective.getClass().getDeclaredMethod("getHandle");
            getHandle.setAccessible(true);
            Object handle = getHandle.invoke(objective);
            ((net.minecraft.world.scores.Objective) handle)
                    .setNumberFormat(net.minecraft.network.chat.numbers.BlankFormat.INSTANCE);
        } catch (Throwable t) {
            if (!HIDE_NUMBERS_WARNED) {
                HIDE_NUMBERS_WARNED = true;
                org.bukkit.Bukkit.getLogger().warning("[Kiban] Could not hide scoreboard numbers: " + t);
            }
        }
    }

    private static org.bukkit.ChatColor leadingChatColor(String text) {
        if (text == null || text.isEmpty()) return null;
        for (int i = 0; i < text.length() - 1; i++) {
            char c = text.charAt(i);
            if (c != org.bukkit.ChatColor.COLOR_CHAR && c != '&') continue;
            org.bukkit.ChatColor color = org.bukkit.ChatColor.getByChar(Character.toLowerCase(text.charAt(i + 1)));
            if (color != null && color.isColor()) return color;
        }
        return null;
    }

    private static Object leadingNamedColor(String text) {
        if (text == null || text.isEmpty()) return null;
        String constantName = null;
        for (int i = 0; i < text.length() - 1; i++) {
            char c = text.charAt(i);
            if (c != org.bukkit.ChatColor.COLOR_CHAR && c != '&') continue;
            switch (Character.toLowerCase(text.charAt(i + 1))) {
                case '0': constantName = "BLACK"; break;
                case '1': constantName = "DARK_BLUE"; break;
                case '2': constantName = "DARK_GREEN"; break;
                case '3': constantName = "DARK_AQUA"; break;
                case '4': constantName = "DARK_RED"; break;
                case '5': constantName = "DARK_PURPLE"; break;
                case '6': constantName = "GOLD"; break;
                case '7': constantName = "GRAY"; break;
                case '8': constantName = "DARK_GRAY"; break;
                case '9': constantName = "BLUE"; break;
                case 'a': constantName = "GREEN"; break;
                case 'b': constantName = "AQUA"; break;
                case 'c': constantName = "RED"; break;
                case 'd': constantName = "LIGHT_PURPLE"; break;
                case 'e': constantName = "YELLOW"; break;
                case 'f': constantName = "WHITE"; break;
                default: continue;
            }
            break;
        }
        if (constantName == null) return null;
        try {
            Class<?> namedTextColorClass = Class.forName("net.kyori.adventure.text.format.NamedTextColor");
            return namedTextColorClass.getField(constantName).get(null);
        } catch (Throwable t) {
            return null;
        }
    }

    @Override
    public ItemStack applyGlowEffect(ItemStack item) {
        if (item == null || item.getType() == org.bukkit.Material.AIR) {
            return item;
        }
        net.minecraft.world.item.ItemStack nms = CraftBridge.asNMSCopy(item);
        nms.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, Boolean.TRUE);
        return CraftBridge.asBukkitCopy(nms);
    }
}
