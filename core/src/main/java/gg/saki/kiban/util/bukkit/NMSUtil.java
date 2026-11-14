package gg.saki.kiban.util.bukkit;

import com.mojang.authlib.GameProfile;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.lang.reflect.Method;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author ROH0N
 */
@UtilityClass
public class NMSUtil {

    private final Pattern VERSIONED_PACKAGE = Pattern.compile("v\\d+_\\d+_R\\d+");
    private final Pattern MAJOR_FROM_NMS = Pattern.compile("(v\\d+_\\d+)_R\\d+");

    private final String nmsVersion;

    private final String majorVersion;

    static {
        String[] parts = Bukkit.getServer().getClass().getName().split("\\.");

        String detectedNms = null;

        if (parts.length >= 5) {
            Matcher m = VERSIONED_PACKAGE.matcher(parts[3]);

            if (m.matches()) {
                detectedNms = parts[3];
            }
        }

        nmsVersion = detectedNms;

        if (nmsVersion != null) {
            Matcher m = MAJOR_FROM_NMS.matcher(nmsVersion);
            majorVersion = m.matches() ? m.group(1) : nmsVersion;
        } else {
            String[] bv = Bukkit.getBukkitVersion().split("-")[0].split("\\.");
            majorVersion = "v" + bv[0] + "_" + (bv.length > 1 ? bv[1] : "0");
        }
    }

    public Object getHandle(World world) {
        try {
            return world.getClass().getMethod("getHandle").invoke(world);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public Object getHandle(Entity entity) {
        try {
            return entity.getClass().getMethod("getHandle").invoke(entity);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public String getVersion() {
        return nmsVersion != null ? nmsVersion : majorVersion;
    }

    public String getMajorVersion() {
        return majorVersion;
    }

    public Class<?> getBukkitClass(String name) {
        try {
            if (nmsVersion != null) {
                return Class.forName("org.bukkit.craftbukkit." + nmsVersion + "." + name);
            }
            return Class.forName("org.bukkit.craftbukkit." + name);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public void sendPacket(Player player, Object packet) {
        sendPacket(player, new Object[]{packet});
    }

    public void sendPacket(Player player, Object[] packets) {
        try {
            Object handle = getHandle(player);
            Object connection = handle.getClass().getField("connection").get(handle);

            Class<?> packetClass = Class.forName("net.minecraft.network.protocol.Packet");
            Method sendMethod;

            try {
                sendMethod = connection.getClass().getMethod("sendPacket", packetClass);
            } catch (NoSuchMethodException ignored) {
                sendMethod = findSinglePacketMethod(connection.getClass(), packetClass);
            }

            for (Object packet : packets) {
                sendMethod.invoke(connection, packet);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private Method findSinglePacketMethod(Class<?> connectionClass, Class<?> packetClass) {
        for (Method m : connectionClass.getMethods()) {
            if (m.getParameterCount() != 1) {
                continue;
            }

            if (!m.getParameterTypes()[0].isAssignableFrom(packetClass)) {
                continue;
            }

            if (m.getReturnType() != void.class) {
                continue;
            }

            return m;
        }
        throw new RuntimeException("No single-packet send method found on " + connectionClass.getName());
    }

    public GameProfile getGameProfile(Player player) {
        try {
            Class<?> nmsPlayer = Class.forName("net.minecraft.world.entity.player.Player");
            return (GameProfile) nmsPlayer.getMethod("getGameProfile").invoke(getHandle(player));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
