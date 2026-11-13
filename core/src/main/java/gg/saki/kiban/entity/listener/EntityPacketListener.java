package gg.saki.kiban.entity.listener;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientAttack;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientInteractEntity;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientInteractEntity.InteractAction;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.entity.Entity;
import gg.saki.kiban.entity.EntityModule;
import gg.saki.kiban.entity.event.EntityInteractEvent;
import gg.saki.kiban.entity.type.hologram.line.HologramLine;
import gg.saki.kiban.entity.type.npc.NPC;
import gg.saki.kiban.util.Pair;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author ROH0N
 */
public class EntityPacketListener extends PacketListenerAbstract implements Listener {

    private final Map<UUID, Pair<InteractAction, Long>> lastInteractions = new ConcurrentHashMap<>();

    public EntityPacketListener() {
        super(PacketListenerPriority.NORMAL);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    private void onPlayerQuit(PlayerQuitEvent event) {
        this.lastInteractions.remove(event.getPlayer().getUniqueId());
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {

        int entityId;
        InteractAction action;

        if (event.getPacketType() == PacketType.Play.Client.ATTACK) {
            entityId = new WrapperPlayClientAttack(event).getEntityId();
            action = InteractAction.ATTACK;
        } else if (event.getPacketType() == PacketType.Play.Client.INTERACT_ENTITY) {
            WrapperPlayClientInteractEntity packet = new WrapperPlayClientInteractEntity(event);
            entityId = packet.getEntityId();
            action = packet.getAction();
        } else {
            return;
        }

        if (action == null) {
            return;
        }

        HologramLine line = Kiban.getInstance().getModule(EntityModule.class).getHologramInteractions().getByHitbox(entityId);
        if (line != null) {
            this.handleHitbox(event, line, action);
            return;
        }

        Entity entity = Kiban.getInstance().getModule(EntityModule.class).getEntityById(entityId);

        if (entity == null) {
            entity = Kiban.getAI().getEntityAI().getNPCByEntityId(entityId);
        }

        if (entity == null) {
            return;
        }

        if (action == InteractAction.ATTACK && entity instanceof NPC && !((NPC) entity).isHitEffects()) {
            event.setCancelled(true);
        }

        if (action == InteractAction.INTERACT_AT && entity instanceof NPC) {
            return;
        }

        Player player = event.getPlayer();
        if (player == null) {
            return;
        }

        Entity target = entity;

        Bukkit.getServer().getScheduler().runTask(Kiban.getInstance(), () -> this.handleInteraction(target, action, player));
    }

    private void handleHitbox(PacketReceiveEvent event, HologramLine line, InteractAction action) {
        event.setCancelled(true);

        if (action == InteractAction.INTERACT_AT) {
            return;
        }

        Player player = event.getPlayer();
        if (player == null) {
            return;
        }

        EntityInteractEvent.EntityInteractAction click = action == InteractAction.ATTACK
                ? EntityInteractEvent.EntityInteractAction.LEFT_CLICK
                : EntityInteractEvent.EntityInteractAction.RIGHT_CLICK;

        Bukkit.getServer().getScheduler().runTask(Kiban.getInstance(), () -> Kiban.getInstance().getModule(EntityModule.class).getHologramInteractions().click(player, line, click));
    }

    private void handleInteraction(Entity entity, InteractAction action, Player player) {
        Pair<InteractAction, Long> pair = this.lastInteractions.get(player.getUniqueId());

        long now = System.currentTimeMillis();
        Long timeSinceLastInteraction = (pair != null) ? now - pair.getSecond() : null;

        if (pair != null && timeSinceLastInteraction != null && timeSinceLastInteraction < entity.getInteractCooldown()) {

            if (timeSinceLastInteraction <= (entity.getInteractCooldown() / 4)) {
                if (player.getGameMode() != GameMode.CREATIVE) {
                    return;
                }

                if (!player.hasPermission("ironman.command.entity")) {
                    return;
                }

                if (entity.getLocation().distanceSquared(player.getLocation()) > 12.0) {
                    return;
                }

                if (action == pair.getFirst()) {
                    return;
                }

                player.performCommand("entity edit " + entity.getId());

                this.lastInteractions.put(player.getUniqueId(), new Pair<>(action, now));
            }

            if (action != InteractAction.ATTACK) {
                return;
            }

        }

        if (entity.getLocation().distanceSquared(player.getLocation()) > 12.0) {
            return;
        }

        EntityInteractEvent.EntityInteractAction actionEvent = null;

        switch (action) {
            case ATTACK: {

                if (entity.getNoDamageTick() > 0) {
                    return;
                }

                actionEvent = EntityInteractEvent.EntityInteractAction.LEFT_CLICK;

                entity.setNoDamageTick(10);
                entity.onLeftClick(player);
                break;
            }
            case INTERACT: {
                actionEvent = EntityInteractEvent.EntityInteractAction.RIGHT_CLICK;

                if (entity instanceof NPC) {
                    NPC npc = (NPC) entity;
                    for (String command : npc.getCommands()) {
                        player.chat("/" + command);
                    }
                }

                entity.onRightClick(player);
                break;
            }

            default: {
                break;
            }
        }

        this.lastInteractions.put(player.getUniqueId(), new Pair<>(action, now));

        if (actionEvent == null) {
            return;
        }

        Bukkit.getServer().getPluginManager().callEvent(new EntityInteractEvent(entity, player, actionEvent));
    }

}
