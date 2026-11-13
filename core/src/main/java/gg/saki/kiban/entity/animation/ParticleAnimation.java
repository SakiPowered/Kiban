package gg.saki.kiban.entity.animation;

import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerParticle;
import gg.saki.kiban.entity.Entity;
import gg.saki.kiban.entity.type.npc.NPC;
import gg.saki.kiban.util.bukkit.ColorUtil;
import gg.saki.kiban.util.bukkit.Packets;
import gg.saki.kiban.util.item.ItemBuilder;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author ROH0N
 */
public abstract class ParticleAnimation implements EntityAnimation {

    private static class State {
        int tick = 0;
    }

    protected static final double TAU = Math.PI * 2;

    private final String id;
    private final String displayName;

    protected final NamedTextColor color;
    protected final DyeColor dyeColor;
    protected final Color particleColor;

    private final Map<UUID, State> states = new ConcurrentHashMap<>();

    private volatile List<WrapperPlayServerParticle> packets = Collections.emptyList();
    private List<WrapperPlayServerParticle> drawing;

    public ParticleAnimation(String id, String displayName, NamedTextColor color) {
        this.id = id;
        this.displayName = displayName;
        this.color = color;
        this.dyeColor = ColorUtil.getDyeColor(this.color);
        this.particleColor = this.dyeColor.getColor();
    }

    public abstract void draw(Entity entity, Location location, int tick);

    public void dust(Location location) {
        this.dust(location, 1.0F);
    }

    public void dust(Location location, float scale) {
        this.drawing.add(Packets.dustPacket(location, this.particleColor, scale));
    }

    public Location offset(Location location, double x, double y, double z) {
        return location.clone().add(x, y, z);
    }

    @Override
    public void onTick(Entity entity) {
        State state = this.states.computeIfAbsent(entity.uuid, k -> new State());

        this.drawing = new ArrayList<>();
        this.draw(entity, entity.getLocation().clone(), state.tick);
        this.packets = this.drawing;
        this.drawing = null;

        if (++state.tick >= 1_000_000) {
            state.tick = 0;
        }
    }

    @Override
    public void onTick(Entity entity, Player player) {
        for (WrapperPlayServerParticle packet : this.packets) {
            Packets.send(player, packet);
        }
    }

    @Override
    public void onDisable(Entity entity) {
        this.states.remove(entity.uuid);
    }

    @Override
    public String getName() {
        return this.id + "_" + this.color.toString().toUpperCase(Locale.ROOT);
    }

    @Override
    public String getDisplayName() {
        return "<" + this.color + "><b>" + this.displayName;
    }

    @Override
    public ItemStack getDisplayItem() {
        return ItemBuilder.of(Material.AIR)
                .wool(this.dyeColor)
                .build();
    }

    @Override
    public boolean isSupported(Entity entity) {
        return entity instanceof NPC;
    }

}
