package gg.saki.kiban.menu;

import com.github.retrooper.packetevents.PacketEvents;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.module.data.KibanModule;
import gg.saki.kiban.menu.dialog.OpenDialog;
import gg.saki.kiban.menu.item.listener.ItemMenuListener;
import gg.saki.kiban.menu.listener.DialogListener;
import gg.saki.kiban.menu.listener.MenuListener;
import gg.saki.kiban.menu.scheduler.MenuScheduler;
import org.bukkit.event.Listener;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author ROH0N
 */
public class MenuModule extends KibanModule<Kiban> {

    private final ConcurrentHashMap<UUID, Menu> menus = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, OpenDialog> dialogs = new ConcurrentHashMap<>();
    private final AtomicInteger dialogSessions = new AtomicInteger();

    private final DialogListener dialogListener = new DialogListener();

    @Override
    public void onEnable(Kiban shard) {
        shard.getServer().getScheduler().runTaskTimer(shard, new MenuScheduler(), 1L, 1L);

        PacketEvents.getAPI().getEventManager().registerListener(this.dialogListener);
    }

    @Override
    public void onDisable(Kiban shard) {
    }

    @Override
    public List<Listener> getListeners() {
        List<Listener> toReturn = new ArrayList<>();

        toReturn.add(new MenuListener());
        toReturn.add(new ItemMenuListener());
        toReturn.add(this.dialogListener);

        return toReturn;
    }


    public List<Menu> getAllMenus() {
        return new ArrayList<>(this.menus.values());
    }

    public Menu getMenuById(UUID uuid) {
        return this.menus.get(uuid);
    }

    public void setMenu(UUID uuid, Menu menu) {
        this.menus.put(uuid, menu);

        this.dialogs.remove(uuid);
    }

    public Menu removeMenu(UUID uuid) {
        return this.menus.remove(uuid);
    }

    public OpenDialog getDialogById(UUID uuid) {
        return this.dialogs.get(uuid);
    }

    public void setDialog(UUID uuid, OpenDialog dialog) {
        this.dialogs.put(uuid, dialog);
    }

    public OpenDialog removeDialog(UUID uuid) {
        return this.dialogs.remove(uuid);
    }

    public int nextDialogSession() {
        return this.dialogSessions.incrementAndGet();
    }
}
