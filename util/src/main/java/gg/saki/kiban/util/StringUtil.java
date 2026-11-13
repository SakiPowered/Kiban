package gg.saki.kiban.util;

import lombok.experimental.UtilityClass;

/**
 * @author ROH0N
 */
@UtilityClass
public class StringUtil {

    public String join(String[] array, String joiner) {
        return join(array, joiner, "and ");
    }

    public String join(String[] array, String joiner, String lastWord) {

        StringBuilder toReturn = new StringBuilder();

        for (int i = 0; i < array.length; i++) {
            toReturn.append(i != 0 ? (i == array.length - 1 ? " " + lastWord : joiner) : "").append(array[i]);
        }

        return toReturn.toString();
    }

    public String repeat(String value, int amount) {

        String toReturn = "";

        for (int i = 0; i <= amount; i++) {
            toReturn += value;
        }

        return toReturn;
    }

    public String capitalize(String word) {

        if (word.isEmpty()) {
            return word;
        }

        return Character.toTitleCase(word.charAt(0)) + word.substring(1);
    }

    public String pluralize(String word, int amount) {

        if (amount == 1) {
            return word;
        }

        return word + (word.charAt(word.length() - 1) == 's' ? "'" : "s");
    }

}
