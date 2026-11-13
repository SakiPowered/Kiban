package gg.saki.kiban.tab.adapter;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import gg.saki.kiban.tab.TabSkins;
import gg.saki.kiban.tab.TabSlot;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

/**
 * @author ROH0N
 */
public class TabAdapterBuilder {

    private final Table<Integer, Integer, TabSlot> slots = HashBasedTable.create();
    private List<String> header = null;
    private List<String> footer = null;

    public void setHeader(List<String> header) {
        this.header = header;
    }

    public void setHeader(String... header) {
        this.header = Arrays.asList(header);
    }

    public void setFooter(List<String> footer) {
        this.footer = footer;
    }

    public void setFooter(String... footer) {
        this.footer = Arrays.asList(footer);
    }

    public void set(int x, int y, String text, int ping, TabSkins.TabSkin skin) {
        this.slots.put(x, y, new TabSlot(ping, text, skin));
    }

    public TabAdapter build() {

        return new TabAdapter() {

            @Override
            public Table<Integer, Integer, TabSlot> getSlots(Player player) {
                return TabAdapterBuilder.this.slots;
            }

            @Override
            public List<String> getHeader(Player player) {
                return TabAdapterBuilder.this.header;
            }

            @Override
            public List<String> getFooter(Player player) {
                return TabAdapterBuilder.this.footer;
            }

        };

    }

}
