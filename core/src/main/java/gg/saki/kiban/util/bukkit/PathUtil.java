package gg.saki.kiban.util.bukkit;

import lombok.experimental.UtilityClass;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.util.BlockIterator;
import org.bukkit.util.Vector;

@UtilityClass
public class PathUtil {

    public boolean isObstructed(Location start, Location finish) {

        if (start.distanceSquared(finish) <= 4.0) {
            return false;
        }

        final Vector direction = finish.toVector().subtract(start.toVector());

        try {

            BlockIterator iterator = new BlockIterator(start.getWorld(), start.toVector(), direction, 0.0, 100);

            while (iterator.hasNext()) {
                Block block = iterator.next();

                if (block.getLocation().equals(finish.getBlock().getLocation())) {
                    return false;
                }

                if (!block.getType().isTransparent() && !block.isLiquid() && !block.isEmpty()) {
                    return true;
                }

            }

        } catch (Exception ignored) {}

        return false;
    }

}
