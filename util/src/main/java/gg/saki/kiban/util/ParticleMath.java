package gg.saki.kiban.util;

import lombok.experimental.UtilityClass;

/**
 * @author ROH0N
 */
@UtilityClass
public class ParticleMath {

    private final int SIN_BITS = 12;
    private final int SIN_MASK = ~(-1 << SIN_BITS);
    private final int SIN_COUNT = SIN_MASK + 1;

    private final double DEG_FULL = 360.0;
    private final double RAD_FULL = Math.PI * 2.0;

    private final double RAD_TO_INDEX = SIN_COUNT / RAD_FULL;
    private final double DEG_TO_INDEX = SIN_COUNT / DEG_FULL;

    private final Double[] sin = new Double[SIN_COUNT];
    private final Double[] cos = new Double[SIN_COUNT];

    static {
        for (int i = 0; i < SIN_COUNT; i++) {
            sin[i] = Math.sin((i + 0.5f) / SIN_COUNT * RAD_FULL);
            cos[i] = Math.cos((i + 0.5f) / SIN_COUNT * RAD_FULL);
        }

        for (int i = 0; i < 360; i += 90) {
            sin[(int) (i * DEG_TO_INDEX) & SIN_MASK] = Math.sin(i * Math.PI / 180.0);
            cos[(int) (i * DEG_TO_INDEX) & SIN_MASK] = Math.cos(i * Math.PI / 180.0);
        }
    }

    public double sin(double rad) {
        return sin[(int) (rad * RAD_TO_INDEX) & SIN_MASK];
    }

    public double cos(double rad) {
        return cos[(int) (rad * RAD_TO_INDEX) & SIN_MASK];
    }

}
