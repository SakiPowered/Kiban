package gg.saki.kiban.entity.type.npc;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author ROH0N
 */
@AllArgsConstructor
@Getter
public enum NPCAnimationType {

    EAT(3),
    SWING(0),
    DAMAGE(1),
    CRITICAL_HIT(4),
    MAGIC_CRITICAL_HIT(5);

    private final int id;
}
