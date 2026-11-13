package gg.saki.kiban.tab;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.module.data.KibanModule;
import gg.saki.kiban.tab.adapter.TabAdapter;
import gg.saki.kiban.tab.adapter.TabAdapterBuilder;
import gg.saki.kiban.tab.listener.TabListener;
import gg.saki.kiban.tab.thread.TabThread;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;


/**
 * @author ROH0N
 */
public class TabModule extends KibanModule<Kiban> {

    private final Map<UUID, Tab> tabs = new ConcurrentHashMap<>();
    @Getter private TabAdapter adapter = null;
    @Getter private final TabSlot filler = new TabSlot(" ".repeat(TabSlot.FILLER_WIDTH)).ping(TabLatency.NO_CONNECTION);

    private final TabThread thread = new TabThread();

    @Override
    public void onEnable(Kiban kiban) {
        this.thread.start();
    }

    @Override
    public void onDisable(Kiban kiban) {
        this.tabs.clear();
        this.thread.interrupt();
    }

    @Override
    public List<Listener> getListeners() {
        List<Listener> toReturn = new ArrayList<>();

        toReturn.add(new TabListener());

        return toReturn;
    }

    public Tab getTabById(UUID id) {
        return this.tabs.get(id);
    }

    public Tab create(Player player) {

        Tab tab = this.tabs.get(player.getUniqueId());

        if (tab == null) {
            tab = Kiban.getAI().createTab(player);

            this.tabs.put(player.getUniqueId(), tab);
        }

        tab.init();

        return tab;
    }

    public void remove(Player player) {
        this.tabs.remove(player.getUniqueId());
    }

    public void destroy(Player player) {
        Tab tab = this.tabs.get(player.getUniqueId());
        if (tab != null) {
            tab.destroy();
        }
    }

    public void setAdapter(TabAdapter adapter) {
        this.adapter = adapter;

        Bukkit.getServer().getOnlinePlayers().forEach(it -> {

            if (adapter == null) {
                this.destroy(it);
                return;
            }

            if (this.tabs.containsKey(it.getUniqueId())) {
                return;
            }

            this.create(it);
        });
    }

    public void setAdapter(Consumer<TabAdapterBuilder> lambda) {
        TabAdapterBuilder builder = new TabAdapterBuilder();
        lambda.accept(builder);
        this.adapter = builder.build();
    }

}
