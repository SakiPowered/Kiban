package gg.saki.kiban.v1_21_R7.util;

import gg.saki.kiban.util.bukkit.NMSUtil;
import lombok.experimental.UtilityClass;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * @author ROH0N
 */
@UtilityClass
public class CraftBridge {

    public final Class<?> CRAFT_ITEM_STACK_CLASS;

    private final Method AS_NMS_COPY;
    private final Method AS_BUKKIT_COPY;
    private final Method AS_CRAFT_COPY;
    private final Field ITEM_STACK_HANDLE;

    private final Method CHAT_FROM_STRING;
    private final Method CHAT_FROM_JSON_OR_STRING;

    private final Method SOUND_TO_MINECRAFT_HOLDER;

    static {
        try {
            CRAFT_ITEM_STACK_CLASS = NMSUtil.getBukkitClass("inventory.CraftItemStack");
            AS_NMS_COPY = CRAFT_ITEM_STACK_CLASS.getMethod("asNMSCopy", ItemStack.class);
            AS_BUKKIT_COPY = CRAFT_ITEM_STACK_CLASS.getMethod("asBukkitCopy", net.minecraft.world.item.ItemStack.class);
            AS_CRAFT_COPY = CRAFT_ITEM_STACK_CLASS.getMethod("asCraftCopy", ItemStack.class);
            ITEM_STACK_HANDLE = CRAFT_ITEM_STACK_CLASS.getDeclaredField("handle");
            ITEM_STACK_HANDLE.setAccessible(true);

            Class<?> craftChatMessage = NMSUtil.getBukkitClass("util.CraftChatMessage");
            CHAT_FROM_STRING = craftChatMessage.getMethod("fromString", String.class);
            CHAT_FROM_JSON_OR_STRING = craftChatMessage.getMethod("fromJSONOrString", String.class);

            Class<?> craftSound = NMSUtil.getBukkitClass("CraftSound");
            SOUND_TO_MINECRAFT_HOLDER = craftSound.getMethod("bukkitToMinecraftHolder", Sound.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }


    public boolean isCraftItemStack(ItemStack item) {
        return CRAFT_ITEM_STACK_CLASS.isInstance(item);
    }

    public net.minecraft.world.item.ItemStack asNMSCopy(ItemStack item) {
        try {
            return (net.minecraft.world.item.ItemStack) AS_NMS_COPY.invoke(null, item);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    public ItemStack asBukkitCopy(net.minecraft.world.item.ItemStack nms) {
        try {
            return (ItemStack) AS_BUKKIT_COPY.invoke(null, nms);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    public ItemStack asCraftCopy(ItemStack item) {
        try {
            return (ItemStack) AS_CRAFT_COPY.invoke(null, item);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    public net.minecraft.world.item.ItemStack itemHandle(ItemStack craftItem) {
        try {
            return (net.minecraft.world.item.ItemStack) ITEM_STACK_HANDLE.get(craftItem);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    public ServerPlayer handle(Player player) {
        return (ServerPlayer) NMSUtil.getHandle(player);
    }

    public ServerLevel handle(World world) {
        return (ServerLevel) NMSUtil.getHandle(world);
    }

    public net.minecraft.world.entity.Entity handle(org.bukkit.entity.Entity entity) {
        return (net.minecraft.world.entity.Entity) NMSUtil.getHandle(entity);
    }

    public Component[] fromString(String text) {
        try {
            return (Component[]) CHAT_FROM_STRING.invoke(null, text);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    public Component fromJSONOrString(String text) {
        try {
            return (Component) CHAT_FROM_JSON_OR_STRING.invoke(null, text);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    @SuppressWarnings("unchecked")
    public Holder<SoundEvent> soundHolder(Sound sound) {
        try {
            return (Holder<SoundEvent>) SOUND_TO_MINECRAFT_HOLDER.invoke(null, sound);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    public BlockState blockState(BlockData data) {
        try {
            Method getState = data.getClass().getMethod("getState");
            return (BlockState) getState.invoke(data);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }
}
