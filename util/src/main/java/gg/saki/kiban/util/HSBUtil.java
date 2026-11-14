package gg.saki.kiban.util;

import lombok.experimental.UtilityClass;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * @author ROH0N
 */
@UtilityClass
public class HSBUtil {

    public Color[] getColorsByInterval(float from, float to, float step) {
        List<Color> colors = new ArrayList<>();

        for (float i : step(from, to - step, step)) {
            colors.add(Color.getHSBColor(i / 360.0F, 1.0F, 1.0F));
        }

        return colors.toArray(new Color[0]);
    }

    public Iterable<Float> step(float start, float endInclusive, float step) {
        if (!Float.isFinite(start)) {
            throw new IllegalArgumentException();
        }

        if (!Float.isFinite(endInclusive)) {
            throw new IllegalArgumentException();
        }

        if (!(step > 0.0)) {
            throw new IllegalArgumentException("Step must be positive, was: " + step + ".");
        }

        List<Float> values = new ArrayList<>();

        Float current = start;

        while (current != null) {
            values.add(current);

            float previous = current;
            Float next;

            if (previous == Float.POSITIVE_INFINITY) {
                next = null;
            } else {
                float calculatedNext = previous + step;

                if (calculatedNext > endInclusive) {
                    next = null;
                } else {
                    next = calculatedNext;
                }
            }

            current = next;
        }

        return values;
    }

}
