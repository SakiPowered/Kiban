package gg.saki.kiban.entity.animation.type;

import net.kyori.adventure.text.format.NamedTextColor;
import gg.saki.kiban.util.bukkit.Packets;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerParticle;
import gg.saki.kiban.entity.Entity;
import gg.saki.kiban.entity.animation.EntityAnimation;
import gg.saki.kiban.entity.type.npc.NPC;
import gg.saki.kiban.util.bukkit.ColorUtil;
import gg.saki.kiban.util.item.ItemBuilder;
import gg.saki.kiban.util.ParticleMath;
import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author ROH0N
 */
public class HelixAnimation implements EntityAnimation {

    private static class State {
        int stepX = 0;
        int stepY = 0;
        boolean reverse = false;
    }

    private final NamedTextColor color;
    private final DyeColor dyeColor;
    private final Color particleColor;

    private final Map<UUID, State> states = new ConcurrentHashMap<>();

    private final int ORBS = 4;
    private final int MAX_STEP_X = 80;
    private final int MAX_STEP_Y = 60;

    private final WrapperPlayServerParticle[] packets = new WrapperPlayServerParticle[4];

    public HelixAnimation(NamedTextColor color) {
        this.color = color;
        this.dyeColor = ColorUtil.getDyeColor(this.color);
        this.particleColor = this.dyeColor.getColor();
    }

    @Override
    public void onTick(Entity entity) {
        State state = this.states.computeIfAbsent(entity.uuid, k -> new State());

        state.stepX++;

        if (state.stepX > MAX_STEP_X) {
            state.stepX = 0;
        }

        if (state.reverse) {

            if (++state.stepY > MAX_STEP_Y) {
                state.reverse = false;
            }

        } else {

            if (--state.stepY < -MAX_STEP_Y) {
                state.reverse = true;
            }

        }

        for (int i = 0; i < ORBS; i++) {

            double dx = -ParticleMath.cos((double) state.stepX / MAX_STEP_X * (Math.PI * 2) + Math.PI * 2 / ORBS * i) * ((MAX_STEP_Y - Math.abs(state.stepY)) / (double) MAX_STEP_Y);
            double dy = (double) state.stepY / MAX_STEP_Y * 1.5;
            double dz = -ParticleMath.sin((double) state.stepX / MAX_STEP_X * (Math.PI * 2) + Math.PI * 2 / ORBS * i) * ((MAX_STEP_Y - Math.abs(state.stepY)) / (double) MAX_STEP_Y);

            this.packets[i] = Packets.dustPacket(entity.getLocation().clone()
                    .add(0.0, 0.8, 0.0)
                    .add(dx, dy, dz), this.particleColor, 1.0F);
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
        return "HELIX_" + this.color.toString().toUpperCase(Locale.ROOT);
    }

    @Override
    public String getDisplayName() {
        return "<" + this.color + "><b>Helix";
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
