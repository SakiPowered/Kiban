package gg.saki.kiban.util.bukkit;

import gg.saki.kiban.util.Pair;
import lombok.experimental.UtilityClass;

/**
 * @author ROH0N
 */
@UtilityClass
public class ScoreboardUtil {

    public String translate(String text) {
        return ChatUtil.legacy(text);
    }

    public Pair<String, String> splitPrefixAndSuffix(String text) {
        return new Pair<>(text, "");
    }
}
