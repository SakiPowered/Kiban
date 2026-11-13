package gg.saki.kiban.entity.animation;

import com.google.gson.annotations.JsonAdapter;
import gg.saki.kiban.entity.Entity;
import gg.saki.kiban.entity.animation.gson.EntityAnimationAdapter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * @author ROH0N
 */
@JsonAdapter(EntityAnimationAdapter.class)
public interface EntityAnimation {

    void onTick(Entity entity);
    void onTick(Entity entity, Player player);

    String getName();
    String getDisplayName();
    ItemStack getDisplayItem();

    boolean isSupported(Entity entity);

    default void onDisable(Entity entity) {

    }

    default Iterable<Double> step(double start, double endInclusive, double step) {

        if (!Double.isFinite(start)) {
            throw new IllegalArgumentException();
        }

        if (!Double.isFinite(endInclusive)) {
            throw new IllegalArgumentException();
        }

        if (!(step > 0.0)) {
            throw new IllegalArgumentException("Step must be positive,was: " + step + ".");
        }

        return () -> new Iterator<>() {
            private double nextValue = start;
            private boolean hasNext = true;

            @Override
            public boolean hasNext() {
                return this.hasNext;
            }

            @Override
            public Double next() {
                if (!this.hasNext) {
                    throw new NoSuchElementException();
                }

                double previous = this.nextValue;

                if (previous == Double.POSITIVE_INFINITY) {
                    this.hasNext = false;
                } else {
                    double next = previous + step;

                    if (next > endInclusive) {
                        this.hasNext = false;
                    } else {
                        this.nextValue = next;
                    }
                }

                return previous;
            }
        };
    }

}
