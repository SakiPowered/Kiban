package gg.saki.kiban.util.bukkit;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.particle.Particle;
import com.github.retrooper.packetevents.protocol.particle.data.ParticleDustData;
import com.github.retrooper.packetevents.protocol.particle.type.ParticleTypes;
import com.github.retrooper.packetevents.protocol.world.BlockFace;
import com.github.retrooper.packetevents.util.Vector3d;
import com.github.retrooper.packetevents.util.Vector3f;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.protocol.world.states.WrappedBlockState;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerBlockChange;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerOpenSignEditor;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerParticle;
import lombok.experimental.UtilityClass;

import java.util.Locale;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;

@UtilityClass
public class Packets {

    public void send(Player player, PacketWrapper<?> packet) {
        if (player == null || packet == null) return;
        PacketEvents.getAPI().getPlayerManager().sendPacket(player, packet);
    }

    public void blockChange(Player player, Location location, Material material, boolean fake) {
        if (player == null || location == null) return;

        WrappedBlockState state = fake
                ? WrappedBlockState.getByString("minecraft:" + material.name().toLowerCase(Locale.ROOT))
                : WrappedBlockState.getByString("minecraft:air");

        send(player, new WrapperPlayServerBlockChange(toVector(location), state.getGlobalId()));
    }

    public void openSignEditor(Player player, Location location) {
        if (player == null || location == null) return;
        send(player, new WrapperPlayServerOpenSignEditor(toVector(location), true));
    }

    public void particle(Player player, String particleName, Location location,
                         float offsetX, float offsetY, float offsetZ, float speed, int count) {
        if (player == null || location == null) return;
        send(player, particlePacket(particleName, location, offsetX, offsetY, offsetZ, speed, count));
    }

    public WrapperPlayServerParticle particlePacket(String particleName, Location location,
                                                    float offsetX, float offsetY, float offsetZ,
                                                    float speed, int count) {
        if (location == null) return null;

        Particle<?> particle = new Particle<>(ParticleTypes.getByName(normalize(particleName)));

        return new WrapperPlayServerParticle(
                particle,
                true,
                new Vector3d(location.getX(), location.getY(), location.getZ()),
                new Vector3f(offsetX, offsetY, offsetZ),
                speed,
                count);
    }

    public WrapperPlayServerParticle dustPacket(Location location, Color color, float scale) {
        if (location == null || color == null) return null;

        Particle<ParticleDustData> particle = new Particle<>(
                ParticleTypes.DUST,
                new ParticleDustData(scale, color.getRed() / 255F, color.getGreen() / 255F, color.getBlue() / 255F));

        return new WrapperPlayServerParticle(
                particle,
                true,
                new Vector3d(location.getX(), location.getY(), location.getZ()),
                new Vector3f(0F, 0F, 0F),
                0F,
                1);
    }

    private String normalize(String particleName) {
        String name = particleName.toLowerCase(Locale.ROOT).trim();
        return name.contains(":") ? name : "minecraft:" + name;
    }

    private Vector3i toVector(Location location) {
        return new Vector3i(location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }

    public BlockFace face(org.bukkit.block.BlockFace bukkitFace) {
        try {
            return BlockFace.valueOf(bukkitFace.name());
        } catch (IllegalArgumentException ignored) {
            return BlockFace.NORTH;
        }
    }
}
