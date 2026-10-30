package gg.saki.kiban.v1_21_R7;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.KibanVersion;
import gg.saki.kiban.entity.ai.EntityAI;
import gg.saki.kiban.tab.Tab;
import gg.saki.kiban.util.ai.NmsAI;
import gg.saki.kiban.v1_21_R7.tab.Tab121;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;

import java.util.function.Consumer;

@KibanVersion(major = 1, minor = 21)
public class KibanAI implements gg.saki.kiban.KibanAI {

    private final NmsAI nmsAI = new KibanNmsAI();
    private final EntityAI entityAI = new KibanEntityAI();

    @Override
    public void onEnable(Kiban shard) {
    }

    @Override
    public void onDisable(Kiban shard) {
    }

    @Override
    public NmsAI getNmsAI() {
        return this.nmsAI;
    }

    @Override
    public EntityAI getEntityAI() {
        return this.entityAI;
    }

    @Override
    public Enchantment getGlowEnchantment() {
        return null;
    }

    @Override
    public Tab createTab(Player player) {
        return new Tab121(player);
    }

    @Override
    public void forEachNearbyOptimized(
            World world,
            double x,
            double y,
            double z,
            double radius,
            Consumer<Player> function
    ) {
        world.getNearbyEntities(new Location(world, x, y, z), radius, radius, radius).forEach(entity -> {
            if (!(entity instanceof Player)) {
                return;
            }

            function.accept((Player) entity);
        });
    }
}
