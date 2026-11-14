package gg.saki.kiban.v1_21_R7.tab;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.tab.Tab;
import gg.saki.kiban.tab.TabModule;
import gg.saki.kiban.tab.TabSkins;
import gg.saki.kiban.tab.TabSlot;
import gg.saki.kiban.tab.adapter.TabAdapter;
import gg.saki.kiban.util.bukkit.ChatUtil;
import gg.saki.kiban.tab.SimpleTabEntry;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundTabListPacket;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.GameType;
import gg.saki.kiban.v1_21_R7.util.CraftBridge;
import org.bukkit.entity.Player;

import java.util.UUID;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author ROH0N
 */
@RequiredArgsConstructor
public class NmsTab implements Tab {

    private static final Component EMPTY_COMPONENT = Component.empty();

    private static final Field PLAYER_INFO_ENTRIES_FIELD;
    private static final Field PLAYER_INFO_ACTIONS_FIELD;

    static {
        try {
            PLAYER_INFO_ENTRIES_FIELD = ClientboundPlayerInfoUpdatePacket.class.getDeclaredField("entries");
            PLAYER_INFO_ENTRIES_FIELD.setAccessible(true);

            PLAYER_INFO_ACTIONS_FIELD = ClientboundPlayerInfoUpdatePacket.class.getDeclaredField("actions");
            PLAYER_INFO_ACTIONS_FIELD.setAccessible(true);
        } catch (NoSuchFieldException e) {
            throw new RuntimeException("NmsTab cannot reflect on ClientboundPlayerInfoUpdatePacket — NMS field names changed.", e);
        }
    }

    private final Player player;

    private List<String> header = null;
    private List<String> footer = null;

    private boolean destroyed = false;

    @Getter private Table<Integer, Integer, TabSlot> slots = HashBasedTable.create();
    private final Table<Integer, Integer, SimpleTabEntry> entries = HashBasedTable.create();

    @Override
    public void init() {
        this.destroyed = false;

        TabAdapter adapter = Kiban.getInstance().getModule(TabModule.class).getAdapter();

        if (adapter == null) {
            return;
        }

        int ping = this.player.getPing();
        Table<Integer, Integer, TabSlot> slots = adapter.getSlots(this.player);
        boolean skinsSupported = adapter.isSkinsSupported(this.player);
        TabSlot filler = adapter.getFiller(this.player);

        this.slots = slots;

        List<ClientboundPlayerInfoUpdatePacket.Entry> entries = new ArrayList<>();

        for (int x = 0; x < Tab.WIDTH; x++) {
            for (int y = 0; y < Tab.LENGTH; y++) {
                TabSlot slot = slots.get(x, y);
                if (slot == null) {
                    slot = filler;
                }

                SimpleTabEntry entry = new SimpleTabEntry(
                        x,
                        y,
                        slot.getText(),
                        slot.getPing() != null ? slot.getPing() : ping,
                        skinsSupported ? slot.getSkin() : TabSkins.DARK_GRAY
                );

                entries.add(new ClientboundPlayerInfoUpdatePacket.Entry(
                        entry.getProfile().id(),
                        entry.getProfile(),
                        true,
                        entry.getPing(),
                        GameType.SURVIVAL,
                        this.displayName(entry.getText()),
                        false,
                        0,
                        null
                ));

                this.entries.put(x, y, entry);
            }
        }

        ServerGamePacketListenerImpl connection = CraftBridge.handle(this.player).connection;
        connection.send(this.buildInfoUpdate(this.allActions(), entries));

        this.header = adapter.getHeader(this.player);
        this.footer = adapter.getFooter(this.player);

        if (this.header == null && this.footer == null) {
            return;
        }

        connection.send(new ClientboundTabListPacket(
                this.componentOf(this.header),
                this.componentOf(this.footer)
        ));
    }

    @Override
    public void update() {
        if (this.destroyed) {
            return;
        }

        TabAdapter adapter = Kiban.getInstance().getModule(TabModule.class).getAdapter();
        if (adapter == null) {
            return;
        }

        int ping = this.player.getPing();
        Table<Integer, Integer, TabSlot> slots = adapter.getSlots(this.player);
        boolean skinsSupported = adapter.isSkinsSupported(this.player);
        TabSlot filler = adapter.getFiller(this.player);

        this.slots = slots;

        List<ClientboundPlayerInfoUpdatePacket.Entry> latencyChanges = new ArrayList<>();
        List<ClientboundPlayerInfoUpdatePacket.Entry> nameChanges = new ArrayList<>();
        List<UUID> skinRemovals = new ArrayList<>();
        List<ClientboundPlayerInfoUpdatePacket.Entry> skinAdds = new ArrayList<>();

        for (int x = 0; x < Tab.WIDTH; x++) {
            for (int y = 0; y < Tab.LENGTH; y++) {
                TabSlot slot = slots.get(x, y);
                SimpleTabEntry entry = this.entries.get(x, y);
                if (entry == null) {
                    continue;
                }

                if (slot == null) {
                    slot = filler;
                }

                if (!entry.getText().equals(slot.getText())) {
                    entry.setText(slot.getText());
                    nameChanges.add(this.buildEntry(entry));
                }

                TabSkins.TabSkin skin = skinsSupported ? slot.getSkin() : TabSkins.DARK_GRAY;
                if (!entry.getSkin().equals(skin)) {
                    skinRemovals.add(entry.getProfile().id());
                    entry.setSkinTexture(skin);
                    skinAdds.add(this.buildEntry(entry));
                }

                int targetPing = slot.getPing() != null ? slot.getPing() : ping;
                if (entry.getPing() != targetPing) {
                    entry.setPing(targetPing);
                    latencyChanges.add(this.buildEntry(entry));
                }
            }
        }

        ServerGamePacketListenerImpl connection = CraftBridge.handle(this.player).connection;

        if (!skinRemovals.isEmpty()) {
            connection.send(new ClientboundPlayerInfoRemovePacket(skinRemovals));
        }
        if (!skinAdds.isEmpty()) {
            connection.send(this.buildInfoUpdate(this.allActions(), skinAdds));
        }
        if (!nameChanges.isEmpty()) {
            connection.send(this.buildInfoUpdate(
                    EnumSet.of(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME),
                    nameChanges
            ));
        }
        if (!latencyChanges.isEmpty()) {
            connection.send(this.buildInfoUpdate(
                    EnumSet.of(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LATENCY),
                    latencyChanges
            ));
        }

        List<String> header = adapter.getHeader(this.player);
        List<String> footer = adapter.getFooter(this.player);

        boolean headerSame = (this.header == null ? header == null : this.header.equals(header));
        boolean footerSame = (this.footer == null ? footer == null : this.footer.equals(footer));
        if (headerSame && footerSame) {
            return;
        }

        this.header = header;
        this.footer = footer;

        if (this.header == null && this.footer == null) {
            return;
        }

        connection.send(new ClientboundTabListPacket(
                this.componentOf(this.header),
                this.componentOf(this.footer)
        ));
    }

    @Override
    public void destroy() {
        this.destroyed = true;

        ServerGamePacketListenerImpl connection = CraftBridge.handle(this.player).connection;

        if (this.header != null || this.footer != null) {
            connection.send(new ClientboundTabListPacket(EMPTY_COMPONENT, EMPTY_COMPONENT));
        }

        List<UUID> ids = this.entries.values().stream()
                .map(it -> it.getProfile().id())
                .collect(Collectors.toList());
        if (!ids.isEmpty()) {
            connection.send(new ClientboundPlayerInfoRemovePacket(ids));
        }
    }

    private ClientboundPlayerInfoUpdatePacket.Entry buildEntry(SimpleTabEntry entry) {
        return new ClientboundPlayerInfoUpdatePacket.Entry(
                entry.getProfile().id(),
                entry.getProfile(),
                true,
                entry.getPing(),
                GameType.SURVIVAL,
                this.displayName(entry.getText()),
                false,
                0,
                null
        );
    }

    private Component displayName(String raw) {
        if (raw == null) {
            return EMPTY_COMPONENT;
        }
        return CraftBridge.fromJSONOrString(ChatUtil.json(raw));
    }

    private EnumSet<ClientboundPlayerInfoUpdatePacket.Action> allActions() {
        return EnumSet.of(
                ClientboundPlayerInfoUpdatePacket.Action.ADD_PLAYER,
                ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LISTED,
                ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LATENCY,
                ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME
        );
    }

    private Component componentOf(List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            return Component.empty();
        }

        MutableComponent result = Component.empty();
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) {
                result.append(Component.literal("\n"));
            }

            String line = lines.get(i);
            if (line == null) {
                continue;
            }

            try {
                result.append(CraftBridge.fromJSONOrString(ChatUtil.json(line)));
            } catch (Throwable t) {
                result.append(Component.literal(line));
            }
        }
        return result;
    }

    private ClientboundPlayerInfoUpdatePacket buildInfoUpdate(
            EnumSet<ClientboundPlayerInfoUpdatePacket.Action> actions,
            List<ClientboundPlayerInfoUpdatePacket.Entry> entries
    ) {
        ClientboundPlayerInfoUpdatePacket packet = new ClientboundPlayerInfoUpdatePacket(actions, Collections.emptyList());
        try {
            PLAYER_INFO_ENTRIES_FIELD.set(packet, entries);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        return packet;
    }
}
