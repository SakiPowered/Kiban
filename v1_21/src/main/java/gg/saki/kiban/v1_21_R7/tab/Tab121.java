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
import gg.saki.kiban.tab.impl.TabEntry18;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundTabListPacket;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.GameType;
import gg.saki.kiban.v1_21_R7.CraftBridge;
import org.bukkit.entity.Player;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.stream.Collectors;

public class Tab121 implements Tab {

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
            throw new RuntimeException("Tab121 cannot reflect on ClientboundPlayerInfoUpdatePacket — NMS field names changed.", e);
        }
    }

    private final Player player;

    private List<String> header = null;
    private List<String> footer = null;

    private boolean destroyed = false;

    private Table<Integer, Integer, TabSlot> slots = HashBasedTable.create();
    private final Table<Integer, Integer, TabEntry18> entries = HashBasedTable.create();

    public Tab121(Player player) {
        this.player = player;
    }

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

                TabEntry18 entry = new TabEntry18(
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
                        displayName(entry.getText()),
                        false,
                        0,
                        null
                ));

                this.entries.put(x, y, entry);
            }
        }

        ServerGamePacketListenerImpl connection = CraftBridge.handle(this.player).connection;
        connection.send(buildInfoUpdate(allActions(), entries));

        this.header = adapter.getHeader(this.player);
        this.footer = adapter.getFooter(this.player);

        if (this.header == null && this.footer == null) {
            return;
        }

        connection.send(new ClientboundTabListPacket(
                componentOf(this.header),
                componentOf(this.footer)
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
        List<java.util.UUID> skinRemovals = new ArrayList<>();
        List<ClientboundPlayerInfoUpdatePacket.Entry> skinAdds = new ArrayList<>();

        for (int x = 0; x < Tab.WIDTH; x++) {
            for (int y = 0; y < Tab.LENGTH; y++) {
                TabSlot slot = slots.get(x, y);
                TabEntry18 entry = this.entries.get(x, y);
                if (entry == null) {
                    continue;
                }

                if (slot == null) {
                    slot = filler;
                }

                if (!entry.getText().equals(slot.getText())) {
                    entry.setText(slot.getText());
                    nameChanges.add(buildEntry(entry));
                }

                TabSkins.TabSkin skin = skinsSupported ? slot.getSkin() : TabSkins.DARK_GRAY;
                if (!entry.getSkin().equals(skin)) {
                    skinRemovals.add(entry.getProfile().id());
                    entry.setSkinTexture(skin);
                    skinAdds.add(buildEntry(entry));
                }

                int targetPing = slot.getPing() != null ? slot.getPing() : ping;
                if (entry.getPing() != targetPing) {
                    entry.setPing(targetPing);
                    latencyChanges.add(buildEntry(entry));
                }
            }
        }

        ServerGamePacketListenerImpl connection = CraftBridge.handle(this.player).connection;

        if (!skinRemovals.isEmpty()) {
            connection.send(new ClientboundPlayerInfoRemovePacket(skinRemovals));
        }
        if (!skinAdds.isEmpty()) {
            connection.send(buildInfoUpdate(allActions(), skinAdds));
        }
        if (!nameChanges.isEmpty()) {
            connection.send(buildInfoUpdate(
                    EnumSet.of(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME),
                    nameChanges
            ));
        }
        if (!latencyChanges.isEmpty()) {
            connection.send(buildInfoUpdate(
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
                componentOf(this.header),
                componentOf(this.footer)
        ));
    }

    @Override
    public void destroy() {
        this.destroyed = true;

        ServerGamePacketListenerImpl connection = CraftBridge.handle(this.player).connection;

        if (this.header != null || this.footer != null) {
            connection.send(new ClientboundTabListPacket(EMPTY_COMPONENT, EMPTY_COMPONENT));
        }

        List<java.util.UUID> ids = this.entries.values().stream()
                .map(it -> it.getProfile().id())
                .collect(Collectors.toList());
        if (!ids.isEmpty()) {
            connection.send(new ClientboundPlayerInfoRemovePacket(ids));
        }
    }

    @Override
    public Table<Integer, Integer, TabSlot> getSlots() {
        return this.slots;
    }

    private ClientboundPlayerInfoUpdatePacket.Entry buildEntry(TabEntry18 entry) {
        return new ClientboundPlayerInfoUpdatePacket.Entry(
                entry.getProfile().id(),
                entry.getProfile(),
                true,
                entry.getPing(),
                GameType.SURVIVAL,
                displayName(entry.getText()),
                false,
                0,
                null
        );
    }

    private static Component displayName(String raw) {
        if (raw == null) {
            return EMPTY_COMPONENT;
        }
        return CraftBridge.fromJSONOrString(ChatUtil.json(raw));
    }

    private static EnumSet<ClientboundPlayerInfoUpdatePacket.Action> allActions() {
        return EnumSet.of(
                ClientboundPlayerInfoUpdatePacket.Action.ADD_PLAYER,
                ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LISTED,
                ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LATENCY,
                ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME
        );
    }

    private static Component componentOf(List<String> lines) {
        if (lines == null || lines.isEmpty()) return Component.empty();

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

    private static ClientboundPlayerInfoUpdatePacket buildInfoUpdate(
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
