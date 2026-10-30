package gg.saki.kiban.tab.adapter;

import com.google.common.collect.Table;
import gg.saki.kiban.tab.TabSlot;
import org.bukkit.entity.Player;

import java.util.List;

public interface TabAdapter {

    Table<Integer, Integer, TabSlot> getSlots(Player player);

    default List<String> getHeader(Player player) {
        return null;
    }

    default List<String> getFooter(Player player) {
        return null;
    }

    default boolean isSkinsSupported(Player player) {
        return true;
    }

    default TabSlot getFiller(Player player) {
        return TabSlot.filler();
    }

}
