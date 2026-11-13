package gg.saki.kiban.bossbar;

import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerBossBar;
import gg.saki.kiban.bossbar.adapter.BossBarAdapter;
import gg.saki.kiban.util.bukkit.ChatUtil;
import gg.saki.kiban.util.bukkit.Packets;
import lombok.AllArgsConstructor;
import net.kyori.adventure.bossbar.BossBar;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.entity.Player;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * @author ROH0N
 */
class BossBarView {

    private final Map<BossBarAdapter, Shown> shown = new LinkedHashMap<>();

    private boolean paused = false;

    synchronized void render(Player player, List<BossBarAdapter> adapters) {

        if (this.paused) {
            return;
        }

        Set<BossBarAdapter> wanted = new HashSet<>(adapters);

        for (BossBarAdapter adapter : adapters) {
            String title = Objects.requireNonNullElse(adapter.getTitle(player), "");
            float progress = (float) Math.max(0.0, Math.min(1.0, adapter.getProgress(player)));
            BarColor color = Objects.requireNonNullElse(adapter.getColor(player), BarColor.WHITE);
            BarStyle style = Objects.requireNonNullElse(adapter.getStyle(player), BarStyle.SOLID);

            Shown current = this.shown.get(adapter);

            if (current == null) {
                current = new Shown(UUID.randomUUID(), title, progress, color, style);
                this.shown.put(adapter, current);
                this.sendAdd(player, current);
                continue;
            }

            if (!title.equals(current.title)) {
                current.title = title;

                WrapperPlayServerBossBar packet = new WrapperPlayServerBossBar(current.uuid, WrapperPlayServerBossBar.Action.UPDATE_TITLE);
                packet.setTitle(ChatUtil.translate(title));
                Packets.send(player, packet);
            }

            if (progress != current.progress) {
                current.progress = progress;

                WrapperPlayServerBossBar packet = new WrapperPlayServerBossBar(current.uuid, WrapperPlayServerBossBar.Action.UPDATE_HEALTH);
                packet.setHealth(progress);
                Packets.send(player, packet);
            }

            if (color != current.color || style != current.style) {
                current.color = color;
                current.style = style;

                WrapperPlayServerBossBar packet = new WrapperPlayServerBossBar(current.uuid, WrapperPlayServerBossBar.Action.UPDATE_STYLE);
                packet.setColor(this.color(color));
                packet.setOverlay(this.overlay(style));
                Packets.send(player, packet);
            }
        }

        Iterator<Map.Entry<BossBarAdapter, Shown>> iterator = this.shown.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<BossBarAdapter, Shown> entry = iterator.next();

            if (!wanted.contains(entry.getKey())) {
                Packets.send(player, new WrapperPlayServerBossBar(entry.getValue().uuid, WrapperPlayServerBossBar.Action.REMOVE));
                iterator.remove();
            }
        }
    }

    synchronized void pause() {
        this.paused = true;
    }

    synchronized void reset(Player player) {
        for (Shown shown : this.shown.values()) {
            Packets.send(player, new WrapperPlayServerBossBar(shown.uuid, WrapperPlayServerBossBar.Action.REMOVE));
        }

        this.shown.clear();
        this.paused = false;
    }

    private void sendAdd(Player player, Shown shown) {
        WrapperPlayServerBossBar packet = new WrapperPlayServerBossBar(shown.uuid, WrapperPlayServerBossBar.Action.ADD);

        packet.setTitle(ChatUtil.translate(shown.title));
        packet.setHealth(shown.progress);
        packet.setColor(this.color(shown.color));
        packet.setOverlay(this.overlay(shown.style));
        packet.setFlags(EnumSet.noneOf(BossBar.Flag.class));

        Packets.send(player, packet);
    }

    private BossBar.Color color(BarColor color) {
        return BossBar.Color.valueOf(color.name());
    }

    private BossBar.Overlay overlay(BarStyle style) {
        return switch (style) {
            case SOLID -> BossBar.Overlay.PROGRESS;
            case SEGMENTED_6 -> BossBar.Overlay.NOTCHED_6;
            case SEGMENTED_10 -> BossBar.Overlay.NOTCHED_10;
            case SEGMENTED_12 -> BossBar.Overlay.NOTCHED_12;
            case SEGMENTED_20 -> BossBar.Overlay.NOTCHED_20;
        };
    }

    @AllArgsConstructor
    private static class Shown {

        private final UUID uuid;
        private String title;
        private float progress;
        private BarColor color;
        private BarStyle style;
    }
}
