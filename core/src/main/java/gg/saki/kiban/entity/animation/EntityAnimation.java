package gg.saki.kiban.entity.animation;

import gg.saki.kiban.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Iterator;
import java.util.NoSuchElementException;

public interface EntityAnimation {

    void onTick(Entity entity);
    void onTick(Entity entity,Player player);

    String getName();
    String getDisplayName();
    ItemStack getDisplayItem();

    boolean isSupported(Entity entity);

    default void onDisable(Entity entity) {

    }

    default Iterable<Double> step(double start, double endInclusive, double step) {

        if (!Double.isFinite(start)) throw new IllegalArgumentException();
        if (!Double.isFinite(endInclusive)) throw new IllegalArgumentException();
        if (!(step > 0.0)) throw new IllegalArgumentException("Step must be positive,was: " + step + ".");

        return () -> new Iterator<>() {
            private double nextValue = start;
            private boolean hasNext = true;

            @Override
            public boolean hasNext() {
                return hasNext;
            }

            @Override
            public Double next() {
                if (!hasNext) {
                    throw new NoSuchElementException();
                }

                double previous = nextValue;

                if (previous == Double.POSITIVE_INFINITY) {
                    hasNext = false;
                } else {
                    double next = previous + step;

                    if (next > endInclusive) {
                        hasNext = false;
                    } else {
                        nextValue = next;
                    }
                }

                return previous;
            }
        };
    }

}
