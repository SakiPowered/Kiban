package gg.saki.kiban.util;

import lombok.experimental.UtilityClass;

import java.util.Map;
import java.util.TreeMap;

/**
 * @author ROH0N
 */
@UtilityClass
public class NumberUtil {

    private final TreeMap<Integer, String> numberToRoman = new TreeMap<>();

    static {
        numberToRoman.put(1, "I");
        numberToRoman.put(4, "IV");
        numberToRoman.put(5, "V");
        numberToRoman.put(9, "IX");
        numberToRoman.put(10, "X");
        numberToRoman.put(40, "XL");
        numberToRoman.put(50, "L");
        numberToRoman.put(90, "XC");
        numberToRoman.put(100, "C");
        numberToRoman.put(400, "CD");
        numberToRoman.put(500, "D");
        numberToRoman.put(900, "CM");
        numberToRoman.put(1000, "M");
    }

    private final TreeMap<String, Integer> romanToNumber = new TreeMap<>();

    static {
        for (Map.Entry<Integer, String> entry : numberToRoman.entrySet()) {
            romanToNumber.put(entry.getValue(), entry.getKey());
        }
    }

    public boolean isInteger(String input) {

        return tryParseInt(input);

    }

    private boolean tryParseInt(String input) {
        try {
            Integer.parseInt(input);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public boolean isShort(String input) {

        return tryParseShort(input);

    }

    private boolean tryParseShort(String input) {
        try {
            Short.parseShort(input);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public String toRoman(int intValue) {

        Integer number = numberToRoman.floorKey(intValue);

        if (intValue == number) {
            String result = numberToRoman.get(intValue);
            return result != null ? result : "";
        }

        String prefix = numberToRoman.get(number);
        return (prefix != null ? prefix : "") + toRoman(intValue - number);
    }

    public int fromRoman(String text) {

        int sum = 0;
        int length = text.length();

        int i = 0;
        while (i < length) {
            String currentSymbol = String.valueOf(text.charAt(i));
            if (i != length - 1 && romanToNumber.get(currentSymbol) < romanToNumber.get(String.valueOf(text.charAt(i + 1)))) {
                sum += romanToNumber.get(String.valueOf(text.charAt(i + 1))) - romanToNumber.get(currentSymbol);
                i++;
            } else {
                sum += romanToNumber.get(currentSymbol);
            }
            i++;
        }

        return sum;
    }

    public double roundToHalf(double value) {
        return Math.round(value * 2) / 2.0;
    }

}
