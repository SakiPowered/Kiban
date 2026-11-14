package gg.saki.kiban.entity.type.hologram;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.entity.Entity;
import gg.saki.kiban.entity.EntityModule;
import gg.saki.kiban.entity.type.hologram.interact.HologramClickAction;
import gg.saki.kiban.util.hologram.LineGeometry;
import gg.saki.kiban.entity.type.hologram.line.HologramLine;
import gg.saki.kiban.entity.type.hologram.line.type.HologramItemLine;
import gg.saki.kiban.entity.type.hologram.line.type.HologramTextLine;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import gg.saki.kiban.entity.type.hologram.render.Billboard;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * @author ROH0N
 */
@Getter
public class Hologram extends Entity {

    public static final double DEFAULT_LINE_GAP = 0.05;
    public static final int DEFAULT_BACKGROUND = 0x40000000;
    public static final double DEFAULT_INTERACT_RANGE = 6.0;

    private List<HologramLine> lines = new ArrayList<>();
    private double lineGap = DEFAULT_LINE_GAP;
    private double interactRange = DEFAULT_INTERACT_RANGE;

    private transient int placeholderTick = 0;

    private Billboard billboard = Billboard.CENTER;
    private Integer backgroundColor = null;
    private float viewRange = 1.0f;

    public Hologram(UUID uuid, String name, Location location, Integer parent) {
        super(uuid, name, location, parent);
    }

    public Hologram(UUID uuid, String name, Location location) {
        this(uuid, name, location, null);
    }

    @Override
    public void init() {
        if (this.lines == null) {
            this.lines = new ArrayList<>();
        }

        if (this.viewRange <= 0) {
            this.viewRange = 1.0f;
        }

        if (this.billboard == null) {
            this.billboard = Billboard.CENTER;
        }

        if (this.lineGap <= 0) {
            this.lineGap = DEFAULT_LINE_GAP;
        }

        if (this.interactRange <= 0) {
            this.interactRange = DEFAULT_INTERACT_RANGE;
        }

        for (HologramLine line : this.lines) {
            line.setParent(this);
            line.heal();
        }
    }

    public Location lineLocation(int index) {
        return this.location.clone().add(0.0, this.totalHeight() - this.dropTo(index), 0.0);
    }

    private double dropTo(int index) {
        double offset = 0.0;

        for (int i = 1; i <= index && i < this.lines.size(); i++) {
            offset += (this.lines.get(i - 1).approximateHeight() + this.lines.get(i).approximateHeight()) / 2.0 + this.lineGap;
        }

        return offset;
    }

    private double totalHeight() {
        return this.lines.isEmpty() ? 0.0 : this.dropTo(this.lines.size() - 1);
    }

    @Override
    public void sendCreatePacket(Player player) {
        this.runSync(() -> {
            for (int i = 0; i < this.lines.size(); i++) {
                HologramLine line = this.lines.get(i);
                line.ensureSpawned(this.lineLocation(i));
                line.showTo(player);
            }
        });
    }

    @Override
    public void sendUpdatePacket(Player player) {
        this.refresh();
    }

    @Override
    public void sendDestroyPacket(Player player) {
        this.runSync(() -> {
            for (HologramLine line : this.lines) {
                line.hideFrom(player);
            }
        });
    }

    @Override
    public void onRemove() {
        this.despawn();
    }

    @Override
    public void onTick() {
        this.tickInteractions();

        if (++this.placeholderTick < 20) {
            return;
        }

        this.placeholderTick = 0;

        if (this.resolveViewers().isEmpty() || Kiban.getInstance().getModule(EntityModule.class).getAdapters().isEmpty()) {
            return;
        }

        this.runSync(() -> {
            if (!this.hasPlaceholders()) {
                return;
            }

            for (HologramLine line : this.lines) {
                line.applyToHandle();
            }
        });
    }

    private void tickInteractions() {
        HologramLine[] lines = this.lines.toArray(new HologramLine[0]);
        boolean interactive = false;

        for (HologramLine line : lines) {
            if (line != null && line.isInteractive()) {
                interactive = true;
                break;
            }
        }

        if (!interactive) {
            return;
        }

        for (Player viewer : this.resolveViewers()) {
            HologramLine aimed = this.findTarget(viewer, lines);
            HologramLine current = Kiban.getInstance().getModule(EntityModule.class).getHologramInteractions().getTarget(viewer);

            if (aimed != null ? aimed != current : current != null && current.getParent() == this) {
                Kiban.getInstance().getModule(EntityModule.class).getHologramInteractions().retarget(viewer, aimed);
            }
        }
    }

    public HologramLine findTarget(Player player) {
        return this.findTarget(player, this.lines.toArray(new HologramLine[0]));
    }

    private HologramLine findTarget(Player player, HologramLine[] lines) {
        if (player.getGameMode() == GameMode.SPECTATOR) {
            return null;
        }

        Location eye = player.getEyeLocation();

        if (!Objects.equals(eye.getWorld(), this.location.getWorld())) {
            return null;
        }

        double reach = this.interactRange + 2.0;

        for (HologramLine line : lines) {
            if (line != null) {
                reach += line.approximateHeight() + this.lineGap;
            }
        }

        if (eye.distanceSquared(this.location) > reach * reach) {
            return null;
        }

        HologramLine nearest = null;
        double nearestDistance = this.interactRange;

        for (HologramLine line : lines) {
            if (line == null || !line.isInteractive() || !line.isSpawned()) {
                continue;
            }

            Location anchor = line.getAnchor();

            if (anchor == null) {
                continue;
            }

            double distance = LineGeometry.raycast(line, anchor, eye, this.billboard, nearestDistance);

            if (distance >= 0) {
                nearest = line;
                nearestDistance = distance;
            }
        }

        return nearest;
    }

    private boolean hasPlaceholders() {
        for (HologramLine line : this.lines) {
            if (line instanceof HologramTextLine && ((HologramTextLine) line).hasPlaceholders()) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void updateLocation(Location location) {
        super.updateLocation(location);
        this.rerender();
    }

    public void refresh() {
        this.runSync(() -> {
            for (int i = 0; i < this.lines.size(); i++) {
                HologramLine line = this.lines.get(i);
                line.teleport(this.lineLocation(i));
                line.applyToHandle();
            }
        });
    }

    public void despawn() {
        this.runSync(() -> {
            for (HologramLine line : this.lines) {
                line.despawn();
            }
        });
    }

    public void lineChanged(HologramLine line) {
        this.runSync(line::applyToHandle);
        this.flagForSave();
    }

    public void addText(String text) {
        HologramTextLine line = new HologramTextLine(text);

        line.setParent(this);

        this.lines.add(line);

        this.rerender();
    }

    public void addText(int slot, String text) {
        HologramTextLine line = new HologramTextLine(text);

        line.setParent(this);

        this.lines.add(Math.max(0, Math.min(slot, this.lines.size())), line);

        this.rerender();
    }

    public HologramTextLine addButton(String text, HologramClickAction action) {
        HologramTextLine line = new HologramTextLine(text);

        line.setGrowOnHover(true);
        line.onClick(action);
        line.setParent(this);

        this.lines.add(line);

        this.rerender();

        return line;
    }

    public void addItem(ItemStack item) {
        HologramItemLine line = new HologramItemLine(item);

        line.setParent(this);

        this.lines.add(line);
        this.rerender();
    }

    public void set(int index, String text) {
        this.setText(index, text);
    }

    public void set(int index, ItemStack item) {
        this.setItem(index, item);
    }

    public void setText(int index, String text) {
        if (index < 0) {
            throw new IllegalArgumentException("Cannot set text at a negative index!");
        }

        if (index > this.lines.size() - 1) {
            this.addText(text);
            return;
        }

        HologramLine line = this.lines.get(index);

        if (line instanceof HologramTextLine) {
            ((HologramTextLine) line).setText(text);
            return;
        }

        HologramTextLine replacement = new HologramTextLine(text);

        replacement.setParent(this);

        this.lines.set(index, replacement);

        this.rerender();
    }

    public void setText(String... lines) {
        for (int i = 0; i < lines.length; i++) {
            if (i <= this.lines.size() - 1) {
                this.setText(i, lines[i]);
            } else {
                this.addText(lines[i]);
            }
        }
    }

    public void setItem(int index, ItemStack item) {
        if (index < 0) {
            throw new IllegalArgumentException("Cannot set item at a negative index!");
        }

        if (index > this.lines.size() - 1) {
            this.addItem(item);
            return;
        }

        HologramLine line = this.lines.get(index);

        if (line instanceof HologramItemLine) {
            ((HologramItemLine) line).setItem(item);
            return;
        }

        HologramItemLine replacement = new HologramItemLine(item);

        replacement.setParent(this);

        this.lines.set(index, replacement);

        this.rerender();
    }

    public void remove(int index) {
        if (index < 0 || index >= this.lines.size()) {
            return;
        }

        HologramLine removed = this.lines.remove(index);

        this.runSync(removed::despawn);
        this.rerender();
    }

    public void moveLine(int index, int delta) {
        int target = index + delta;

        if (index < 0 || index >= this.lines.size() || target < 0 || target >= this.lines.size()) {
            return;
        }

        Collections.swap(this.lines, index, target);

        this.rerender();
    }

    public HologramLine getLine(int index) {
        return index < 0 || index >= this.lines.size() ? null : this.lines.get(index);
    }

    public int size() {
        return this.lines.size();
    }

    public void setLineGap(double lineGap) {
        this.lineGap = lineGap;
        this.rerender();
    }

    public void setBillboard(Billboard billboard) {
        this.billboard = billboard;
        this.refresh();
        this.flagForSave();
    }

    public void setBackgroundColor(Integer backgroundColor) {
        this.backgroundColor = backgroundColor;
        this.refresh();
        this.flagForSave();
    }

    public void setViewRange(float viewRange) {
        this.viewRange = viewRange;
        this.refresh();
        this.flagForSave();
    }

    public void setInteractRange(double interactRange) {
        this.interactRange = interactRange > 0 ? interactRange : DEFAULT_INTERACT_RANGE;
        this.flagForSave();
    }

    public void rerender() {
        List<Player> viewers = this.resolveViewers();

        this.runSync(() -> {
            for (HologramLine line : this.lines) {
                line.despawn();
            }

            for (Player player : viewers) {
                for (int i = 0; i < this.lines.size(); i++) {
                    HologramLine line = this.lines.get(i);
                    line.ensureSpawned(this.lineLocation(i));
                    line.showTo(player);
                }
            }
        });
        this.flagForSave();
    }

    @Override
    public void sendToAll(Consumer<Player> lambda) {
        if (this.parent == null) {
            super.sendToAll(lambda);
            return;
        }

        Entity parentEntity = Kiban.getInstance().getModule(EntityModule.class).getEntityById(this.parent);

        if (parentEntity != null) {
            parentEntity.sendToAll(lambda);
        } else {
            super.sendToAll(lambda);
        }
    }

    private List<Player> resolveViewers() {
        if (this.parent != null) {
            Entity parentEntity = Kiban.getInstance().getModule(EntityModule.class).getEntityById(this.parent);

            if (parentEntity != null) {
                return parentEntity.getAllViewers();
            }
        }

        return this.getAllViewers();
    }

    private void runSync(Runnable runnable) {
        if (Bukkit.isPrimaryThread()) {
            runnable.run();
        } else {
            Bukkit.getServer().getScheduler().runTask(Kiban.getInstance(), runnable);
        }
    }
}
