package gg.saki.kiban.tab;

import com.google.common.collect.Table;

/**
 * @author ROH0N
 */
public interface Tab {

    void init();
    void update();
    void destroy();

    Table<Integer, Integer, TabSlot> getSlots();

    int WIDTH = 4;
    int LENGTH = 20;
}
