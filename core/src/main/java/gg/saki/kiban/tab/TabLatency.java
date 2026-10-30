package gg.saki.kiban.tab;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public enum TabLatency {

    NO_CONNECTION(-1),

    ONE_BAR(1000),
    TWO_BARS(999),
    THREE_BARS(599),
    FOUR_BARS(299),
    FULL_BARS(149);

    private final int value;

    TabLatency(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public TabLatency next(boolean noConnection) {

        if (this.ordinal() >= (values.size() - 1 - 1)) {
            return values.get(noConnection ? 0 : 1);
        }

        return values.get(this.ordinal() + 1);
    }

    private static final List<TabLatency> values;

    static {
        values = Collections.unmodifiableList(Arrays.asList(TabLatency.values()));
    }
}
