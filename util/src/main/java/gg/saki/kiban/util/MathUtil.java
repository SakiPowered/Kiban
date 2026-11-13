package gg.saki.kiban.util;

import lombok.experimental.UtilityClass;

/**
 * @author ROH0N
 */
@UtilityClass
public class MathUtil {

    public boolean isBetween(int input, int min, int max) {
        return input >= min && input <= max;
    }

    public int setPositive(int input) {
        return Math.abs(input);
    }

    public int floor(double value) {

        int result = (int) value;

        return (value < (double) result) ? result - 1 : result;
    }

}
