package gg.saki.kiban.entity.type.npc;

/**
 * @author ROH0N
 */
public enum NPCMainHand {

    RIGHT,
    LEFT;

    public NPCMainHand opposite() {
        return this == RIGHT ? LEFT : RIGHT;
    }

}
