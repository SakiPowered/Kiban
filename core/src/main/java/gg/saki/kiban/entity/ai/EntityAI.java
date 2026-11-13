package gg.saki.kiban.entity.ai;

import gg.saki.kiban.entity.Entity;
import gg.saki.kiban.entity.type.hologram.render.HologramRenderer;
import gg.saki.kiban.entity.type.npc.NPC;
import org.bukkit.entity.Player;

/**
 * @author ROH0N
 */
public interface EntityAI {

    void sendNPCCreatePacket(Player player, NPC npc);
    void sendNPCUpdatePacket(Player player, NPC npc);
    void sendNPCRefreshPacket(Player player, NPC npc);
    void sendNPCDestroyPacket(Player player, NPC npc);

    void hideNameTag(Player player, NPC npc);

    void handleEntityViewerTick(Entity entity);

    void sendNPCAppearanceUpdate(NPC npc);

    void rotateNPC(Player player, NPC npc, float yaw, float pitch, boolean headOnly);

    void swingNPC(Player player, NPC npc);

    HologramRenderer getHologramRenderer();

    default void sendNPCGlowUpdate(NPC npc) {
    }

    default void sendNPCGlowUpdate(Player player, NPC npc) {
    }

    default void removeNPCEntity(NPC npc) {
    }

    default NPC getNPCByEntityId(int entityId) {
        return null;
    }
}
