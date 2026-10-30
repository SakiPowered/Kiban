package gg.saki.kiban.entity.animation.type;

import gg.saki.kiban.util.bukkit.Packets;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerParticle;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.entity.Entity;
import gg.saki.kiban.entity.animation.EntityAnimation;
import gg.saki.kiban.entity.type.npc.NPC;
import gg.saki.kiban.util.bukkit.ColorUtil;
import gg.saki.kiban.util.bukkit.NMSUtil;
import gg.saki.kiban.util.item.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class RingsAnimation implements EntityAnimation {

    private static final class State {
        int tick = 0;
    }

    private final Map<UUID, State> states = new ConcurrentHashMap<>();
    private final double distance = 0.8;

    private final ChatColor color;
    private final DyeColor dyeColor;
    private final Color particleColor;

    private final WrapperPlayServerParticle[] packets = new WrapperPlayServerParticle[2];

    private Location yin;
    private Location yang;

    public RingsAnimation(ChatColor color) {
        this.color = color;
        this.dyeColor = ColorUtil.getDyeColor(this.color);
        this.particleColor = this.dyeColor.getColor();
    }

    @Override
    public void onTick(Entity entity) {
        State state = this.states.computeIfAbsent(entity.uuid, k -> new State());

        state.tick++;

        Location location = entity.getLocation().clone().add(0.0, 1.0, 0.0);

        double yAngle;
        if (state.tick + 1 >= 40) {
            yAngle = (state.tick - 40 + 1) * (2 * Math.PI) / 80;
        } else {
            yAngle = (state.tick + 40 + 1) * (2 * Math.PI) / 80;
        }

        double yinAngle = (state.tick + 1) * (2 * Math.PI) / 80;

        this.yin = location.clone().add(this.distance * Math.cos(yinAngle), 0.0, this.distance * Math.sin(yinAngle));
        this.yang = location.clone().add(this.distance * Math.cos(yAngle), 0.0, this.distance * Math.sin(yAngle));

        this.packets[0] = Packets.dustPacket(this.yin, this.particleColor, 1.0F);
        this.packets[1] = Packets.dustPacket(this.yang, this.particleColor, 1.0F);

        if (state.tick >= 80) {
            state.tick = 0;
        }
    }

    @Override
    public void onDisable(Entity entity) {
        this.states.remove(entity.uuid);
    }

    @Override
    public void onTick(Entity entity, Player player) {
        for (WrapperPlayServerParticle packet : this.packets) {
            Packets.send(player, packet);
        }
    }

    @Override
    public String getName() {
        return "Rings_" + this.color.name();
    }

    @Override
    public String getDisplayName() {
        return "<" + this.color.name().toLowerCase() + "><b>Rings";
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
