package gg.saki.kiban.util.item;

/**
 * @author ROH0N
 */
public enum ItemPart {

    HAND,
    HELMET,
    CHESTPLATE,
    LEGGINGS,
    BOOTS;

    public static ItemPart findBySlot(int slot) {
        for (ItemPart it : values()) {
            if (it.ordinal() == slot) {
                return it;
            }
        }

        return null;
    }

}
