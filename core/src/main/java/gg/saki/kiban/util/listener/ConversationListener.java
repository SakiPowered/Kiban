package gg.saki.kiban.util.listener;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientUpdateSign;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.util.bukkit.Packets;
import gg.saki.kiban.util.conversation.ConversationBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class ConversationListener extends PacketListenerAbstract {

    public ConversationListener() {
        super(PacketListenerPriority.NORMAL);
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {

        if (event.getPacketType() != PacketType.Play.Client.UPDATE_SIGN) {
            return;
        }

        Player player = event.getPlayer();
        if (player == null) {
            return;
        }

        var cachedEntry = ConversationBuilder.cache.get(player.getUniqueId());
        if (cachedEntry == null || cachedEntry.position == null) {
            return;
        }

        WrapperPlayClientUpdateSign packet = new WrapperPlayClientUpdateSign(event);
        Vector3i position = packet.getBlockPosition();

        final Location playerPosition = cachedEntry.position;

        if (position.getX() != playerPosition.getBlockX()
                || position.getY() != playerPosition.getBlockY()
                || position.getZ() != playerPosition.getBlockZ()) {
            return;
        }

        final List<String> text = new ArrayList<>();
        String[] lines = packet.getTextLines();
        if (lines != null) {
            for (String line : lines) {
                text.add(line != null ? line : "");
            }
        }

        final World world = playerPosition.getWorld();

        Packets.blockChange(player,
                new Location(world, position.getX(), position.getY(), position.getZ()),
                playerPosition.getBlock().getType(),
                false);

        boolean allEmpty = true;
        for (String s : text) {
            if (s != null && !s.isEmpty()) {
                allEmpty = false;
                break;
            }
        }

        if (text.isEmpty() || allEmpty) {
            return;
        }

        Bukkit.getServer().getScheduler().runTask(Kiban.getInstance(), () -> {

            final var conversation = ConversationBuilder.cache.remove(player.getUniqueId());
            if (conversation == null) {
                return;
            }

            Runnable runnable = () -> {
                if (conversation.predicate != null) {
                    conversation.predicate.test(text.toArray(new String[0]));
                }

                Bukkit.getServer().getScheduler().runTask(Kiban.getInstance(), () -> {
                    if (conversation.menu != null) {
                        conversation.menu.open(player);
                    }
                });
            };

            if (conversation.async) {
                Bukkit.getServer().getScheduler().runTaskAsynchronously(Kiban.getInstance(), runnable);
            } else {
                runnable.run();
            }
        });
    }
}
