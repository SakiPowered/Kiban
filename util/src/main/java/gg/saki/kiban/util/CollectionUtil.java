package gg.saki.kiban.util;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import gg.saki.kiban.util.Pair;
import lombok.experimental.UtilityClass;

/**
 * @author ROH0N
 */
@UtilityClass
public class CollectionUtil {

    @SafeVarargs
    public <R, C, V> Table<R, C, V> hashTableOf(Pair<Pair<R, C>, V>... pairs) {
        Table<R, C, V> table = HashBasedTable.create();

        for (Pair<Pair<R, C>, V> pair : pairs) {
            Pair<R, C> key = pair.getFirst();

            V value = pair.getSecond();

            table.put(key.getFirst(), key.getSecond(), value);
        }

        return table;
    }

}
