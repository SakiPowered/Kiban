package gg.saki.kiban.entity.type.npc;

/**
 * @author ROH0N
 */
public enum NPCPose {

    STANDING,
    SNEAKING,
    SWIMMING,
    FALL_FLYING,
    SLEEPING;

    public NPCPose next() {
        NPCPose[] values = values();
        return values[(this.ordinal() + 1) % values.length];
    }

}
