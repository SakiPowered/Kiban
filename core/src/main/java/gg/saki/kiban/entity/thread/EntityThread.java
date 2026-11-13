package gg.saki.kiban.entity.thread;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.entity.Entity;
import gg.saki.kiban.entity.EntityModule;
import gg.saki.kiban.entity.EntityVisibility;
import gg.saki.kiban.entity.animation.EntityAnimation;
import gg.saki.kiban.entity.type.npc.NPC;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ConcurrentModificationException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * @author ROH0N
 */
public class EntityThread extends Thread implements Listener {

    private int tick = 0;

    public EntityThread() {
        super("Kiban - Entity Thread");
    }

    @Override
    public void run() {

        while (true) {

            boolean tickViewers = false;

            if (++this.tick > 20) {
                this.tick = 0;
                tickViewers = true;
            }

            try {
                for (Entity entity : Kiban.getInstance().getModule(EntityModule.class).getAllEntities()) {

                    if (entity.getVisibility() == EntityVisibility.HIDDEN) {
                        continue;
                    }

                    if (tickViewers) {
                        Entity entityRef = entity;
                        Bukkit.getServer().getScheduler().runTask(Kiban.getInstance(), () -> {
                            try {
                                Kiban.getAI().getEntityAI().handleEntityViewerTick(entityRef);
                            } catch (ConcurrentModificationException e) {
                                Kiban.getInstance().getLogger().info("Forge entity tracker would have crashed the thread but it has been prevented.");
                            }
                        });
                    }

                    List<Player> viewers = entity.getAllViewers();

                    if (entity.isInitialized()) {
                        entity.setTick(this.tick);
                        entity.onTick();

                        if (entity instanceof NPC) {
                            NPC npc = (NPC) entity;
                            if (npc.isFaces()) {

                                Set<UUID> outsideOfFacing = new HashSet<>(npc.getLookingTowards());

                                Kiban.getAI().forEachNearbyOptimized(npc.getLocation().getWorld(), npc.getLocation().getX(), npc.getLocation().getY(), npc.getLocation().getZ(), NPC.FACE_DISTANCE, (player) -> {

                                    if (outsideOfFacing.contains(player.getUniqueId())) {
                                        outsideOfFacing.remove(player.getUniqueId());
                                    }

                                    npc.lookTowardsPlayer(player, false);
                                });

                                if (!outsideOfFacing.isEmpty()) {

                                    for (UUID uuid : outsideOfFacing) {
                                        npc.getLookingTowards().remove(uuid);

                                        Player player = Bukkit.getServer().getPlayer(uuid);

                                        if (player == null) {
                                            continue;
                                        }

                                        Kiban.getAI().getEntityAI().rotateNPC(
                                                player,
                                                npc,
                                                npc.getLocation().getYaw(),
                                                npc.getLocation().getPitch(),
                                                false
                                        );
                                        Kiban.getAI().getEntityAI().swingNPC(player, npc);
                                    }
                                }
                            }
                        }

                    }

                    for (EntityAnimation animation : entity.getAnimations()) {
                        animation.onTick(entity);
                        for (Player viewer : viewers) {
                            animation.onTick(entity, viewer);
                        }
                    }
                }
            } catch (ConcurrentModificationException ignored) {
            }

            try {
                Thread.sleep(50L);
            } catch (InterruptedException e) {
                break;
            }
        }

    }

    public void setupDamageTickTask() {
        new BukkitRunnable() {

            @Override
            public void run() {

                for (Entity entity : Kiban.getInstance().getModule(EntityModule.class).getAllEntities()) {

                    if (entity.getVisibility() == EntityVisibility.HIDDEN) {
                        continue;
                    }

                    if (entity.getNoDamageTick() > 0) {
                        entity.setNoDamageTick(entity.getNoDamageTick() - 1);
                    }

                }

            }

        }.runTaskTimerAsynchronously(Kiban.getInstance(), 0L, 0L);
    }

}
