package gg.saki.kiban.util.bukkit;

import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;

/**
 * @author ROH0N
 */
@UtilityClass
public class ServerVersion {

    private final int major;
    private final int minor;

    static {
        String raw = NMSUtil.getMajorVersion();
        int parsedMajor = 1;
        int parsedMinor = 0;

        try {
            String[] parts = raw.startsWith("v") ? raw.substring(1).split("_") : raw.split("_");

            parsedMajor = Integer.parseInt(parts[0]);

            if (parts.length > 1) {
                parsedMinor = Integer.parseInt(parts[1]);
            }
        } catch (RuntimeException ignored) {
            parsedMajor = 1;
            parsedMinor = 13;
        }

        major = parsedMajor;
        minor = parsedMinor;
    }

    public int getMajor() {
        return major;
    }

    public int getMinor() {
        return minor;
    }


    public boolean isAtLeast(int otherMajor, int otherMinor) {
        return major != otherMajor ? major > otherMajor : minor >= otherMinor;
    }

    public boolean isAtLeast(int otherMajor, int otherMinor, int otherPatch) {
        if (major != otherMajor) {
            return major > otherMajor;
        }

        if (minor != otherMinor) {
            return minor > otherMinor;
        }

        return getPatch() >= otherPatch;
    }

    private int getPatch() {
        try {
            String[] parts = Bukkit.getBukkitVersion().split("-")[0].split("\\.");

            return parts.length > 2 ? Integer.parseInt(parts[2]) : 0;
        } catch (RuntimeException ignored) {
            return 0;
        }
    }

    public String asString() {
        return major + "." + minor;
    }
}
