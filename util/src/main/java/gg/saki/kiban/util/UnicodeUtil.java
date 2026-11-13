package gg.saki.kiban.util;

import lombok.experimental.UtilityClass;

/**
 * @author ROH0N
 */
@UtilityClass
public class UnicodeUtil {

    public final char BLOCK = '⬛';
    public final String COINS = "⛁";
    public final char SMALL_BLOCK = '▌';

    public final String HEART = "❤";
    public final String CAUTION = "⚠";
    public final String EXP_SYMBOL = "✪";
    public final String SMALL_ARROW = "►";
    public final String CREDITS = "\uD83E\uDE99";
    public final String MONEY_BAG = "\uD83D\uDCB0";
    public final String STAR = "✦";

    public final String DOUBLE_CROSS_SWORD = "⚔";

    public final String DOT_SYMBOL = "●";
    public final String BULLETIN_POINT = "•";

    public final String DOUBLE_ARROW_LEFT = "«";
    public final String DOUBLE_ARROW_RIGHT = "»";
    public final String SWAP_ARROWS = "⇄";

    public final String VERTICAL_LINE = "┃";
    public final String THICK_VERTICAL_LINE = "❙";

    public final String CHECK_MARK = "✔";
    public final String CROSSED_MARK = "✖";

    public final String INFO = "ⓘ";
    public final String SWORD = "🗡";
    public final String FLAG = "⚑";
    public final String GLOBE = "🌐";
    public final String CLOCK = "◷";

    public final String IRON_SWORD_SPRITE = sprite("item/iron_sword");

    public String sprite(String texture) {
        return "<sprite:items:" + texture + ">";
    }

    public String head(String nameOrUuid) {
        return "<head:" + nameOrUuid + ">";
    }

}
