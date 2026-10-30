package gg.saki.kiban.entity.type.npc;

public enum NPCMainHand {

    RIGHT,
    LEFT;

    public NPCMainHand opposite() {
        return this == RIGHT ? LEFT : RIGHT;
    }

}
