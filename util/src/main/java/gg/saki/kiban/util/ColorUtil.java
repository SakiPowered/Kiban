package gg.saki.kiban.util;

import lombok.experimental.UtilityClass;

import java.awt.Color;

@UtilityClass
public class ColorUtil {

    private final char[] LEGACY_CODES = "0123456789abcdef".toCharArray();
    private final int[][] LEGACY_RGB = {
            {0, 0, 0},       {0, 0, 170},     {0, 170, 0},     {0, 170, 170},
            {170, 0, 0},     {170, 0, 170},   {255, 170, 0},   {170, 170, 170},
            {85, 85, 85},    {85, 85, 255},   {85, 255, 85},   {85, 255, 255},
            {255, 85, 85},   {255, 85, 255},  {255, 255, 85},  {255, 255, 255}
    };

    public String gradient(String text, Color from, Color to, boolean hex, boolean bold) {
        return gradient(text, hex, bold, from, to);
    }

    public String gradient(String text, boolean hex, boolean bold, Color... stops) {
        if (stops.length == 0) {
            return text;
        }

        StringBuilder sb = new StringBuilder();
        int len = text.length();
        int segments = stops.length - 1;

        for (int i = 0; i < len; i++) {
            Color color;
            if (segments == 0) {
                color = stops[0];
            } else {
                float global = (len == 1) ? 0f : (float) i / (len - 1);
                float scaled = global * segments;
                int idx = Math.min((int) scaled, segments - 1);
                float t = scaled - idx;
                Color from = stops[idx];
                Color to = stops[idx + 1];
                int r = Math.round(from.getRed()   + t * (to.getRed()   - from.getRed()));
                int g = Math.round(from.getGreen() + t * (to.getGreen() - from.getGreen()));
                int b = Math.round(from.getBlue()  + t * (to.getBlue()  - from.getBlue()));
                color = new Color(r, g, b);
            }

            appendColor(sb, color, hex, bold);
            sb.append(text.charAt(i));
        }
        return sb.toString();
    }

    public String rainbow(String text, float phase, boolean hex, boolean bold) {
        StringBuilder sb = new StringBuilder();
        int len = text.length();
        for (int i = 0; i < len; i++) {
            float hue = (phase + (len == 0 ? 0f : (float) i / len)) % 1f;
            if (hue < 0f) hue += 1f;
            appendColor(sb, Color.getHSBColor(hue, 1f, 1f), hex, bold);
            sb.append(text.charAt(i));
        }
        return sb.toString();
    }

    private Color interpolate(double t, Color... stops) {
        if (stops.length == 1) {
            return stops[0];
        }

        int segments = stops.length - 1;
        double scaled = t * segments;
        int idx = Math.min((int) scaled, segments - 1);
        double f = scaled - idx;

        Color from = stops[idx];
        Color to = stops[idx + 1];
        int r = (int) Math.round(from.getRed()   + f * (to.getRed()   - from.getRed()));
        int g = (int) Math.round(from.getGreen() + f * (to.getGreen() - from.getGreen()));
        int b = (int) Math.round(from.getBlue()  + f * (to.getBlue()  - from.getBlue()));
        return new Color(r, g, b);
    }

    private void appendColor(StringBuilder sb, Color color, boolean hex, boolean bold) {
        if (hex) {
            sb.append('§').append('x');
            String h = String.format("%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
            for (int j = 0; j < 6; j++) {
                sb.append('§').append(h.charAt(j));
            }
        } else {
            sb.append('§').append(nearestLegacy(color.getRed(), color.getGreen(), color.getBlue()));
        }

        if (bold) sb.append('§').append('l');
    }

    public Color fromLegacy(char code) {
        char lower = Character.toLowerCase(code);
        for (int i = 0; i < LEGACY_CODES.length; i++) {
            if (LEGACY_CODES[i] == lower) {
                int[] rgb = LEGACY_RGB[i];
                return new Color(rgb[0], rgb[1], rgb[2]);
            }
        }
        return Color.WHITE;
    }

    private char nearestLegacy(int r, int g, int b) {
        int best = 0;
        int bestDist = Integer.MAX_VALUE;
        for (int i = 0; i < LEGACY_RGB.length; i++) {
            int dr = r - LEGACY_RGB[i][0];
            int dg = g - LEGACY_RGB[i][1];
            int db = b - LEGACY_RGB[i][2];
            int dist = dr * dr + dg * dg + db * db;
            if (dist < bestDist) {
                bestDist = dist;
                best = i;
            }
        }
        return LEGACY_CODES[best];
    }
}
