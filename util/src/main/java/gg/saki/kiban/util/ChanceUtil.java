package gg.saki.kiban.util;

import lombok.experimental.UtilityClass;

import java.util.concurrent.ThreadLocalRandom;

/**
 * @author ROH0N
 */
@UtilityClass
public class ChanceUtil {

    public int pick(int range) {
        return pick(0, range);
    }

    public int pick(int min, int max) {
        return ThreadLocalRandom.current().nextInt(min, max);
    }

    public boolean random() {
        return ThreadLocalRandom.current().nextBoolean();
    }

    public boolean percent(int chance) {
        return ThreadLocalRandom.current().nextInt(100) >= 100 - chance;
    }

    public boolean percent(double chance) {
        return ThreadLocalRandom.current().nextDouble(100.0) >= 100.0 - chance;
    }

}
