package gg.saki.kiban.util;

import lombok.AllArgsConstructor;
import lombok.Data;


/**
 * @author ROH0N
 */
@Data
@AllArgsConstructor
public class Pair<A, B> {

    private final A first;
    private final B second;

    public static <A, B> Pair<A, B> of(A first, B second) {
        return new Pair<>(first, second);
    }
}