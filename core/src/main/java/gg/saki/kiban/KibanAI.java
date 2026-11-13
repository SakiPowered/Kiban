package gg.saki.kiban;

import gg.saki.kiban.entity.ai.EntityAI;
import gg.saki.kiban.tab.Tab;
import gg.saki.kiban.util.ai.NmsAI;
import org.bukkit.World;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;

import java.util.function.Consumer;

/**
 * @author ROH0N
 */
public interface KibanAI {

    void onEnable(Kiban kiban);
    void onDisable(Kiban kiban);

    NmsAI getNmsAI();
    EntityAI getEntityAI();
    Enchantment getGlowEnchantment();

    Tab createTab(Player player);

    void forEachNearbyOptimized(World world, double x, double y, double z, double radius, Consumer<Player> function);
}
