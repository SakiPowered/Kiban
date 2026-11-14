package gg.saki.kiban.entity.type.hologram.line;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.entity.EntityModule;
import gg.saki.kiban.entity.event.EntityInteractEvent.EntityInteractAction;
import gg.saki.kiban.entity.type.hologram.Hologram;
import gg.saki.kiban.entity.type.hologram.interact.HologramClickAction;
import gg.saki.kiban.util.hologram.LineGeometry;
import gg.saki.kiban.entity.type.hologram.render.Billboard;
import gg.saki.kiban.entity.type.hologram.render.HologramRenderer;
import gg.saki.kiban.entity.type.hologram.render.LineHandle;
import gg.saki.kiban.entity.type.hologram.render.LineSpec;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ROH0N
 */
@Getter
public abstract class HologramLine {

    public static final float DEFAULT_HOVER_SCALE = 1.25f;

    public static final int HOVER_TICKS = 3;

    protected float scaleX = 1f;
    protected float scaleY = 1f;
    protected float scaleZ = 1f;

    protected float rotX = 0f;
    protected float rotY = 0f;
    protected float rotZ = 0f;

    protected float transX = 0f;
    protected float transY = 0f;
    protected float transZ = 0f;

    protected boolean clickable = false;
    protected List<String> clickCommands = new ArrayList<>();
    protected boolean growOnHover = false;
    protected float hoverScale = DEFAULT_HOVER_SCALE;

    protected transient LineHandle handle;
    protected transient LineHandle hitbox;
    protected transient volatile Location anchor;
    @Setter protected transient Hologram parent;
    protected transient HologramClickAction clickAction;

    public void heal() {
        if (this.scaleX <= 0f) {
            this.scaleX = 1f;
        }

        if (this.scaleY <= 0f) {
            this.scaleY = 1f;
        }

        if (this.scaleZ <= 0f) {
            this.scaleZ = 1f;
        }

        if (this.clickCommands == null) {
            this.clickCommands = new ArrayList<>();
        }

        if (this.hoverScale <= 0f) {
            this.hoverScale = DEFAULT_HOVER_SCALE;
        }
    }

    public boolean isSpawned() {
        return this.handle != null && this.handle.isValid();
    }

    public void ensureSpawned(Location location) {
        if (this.isSpawned()) {
            return;
        }

        if (location == null || location.getWorld() == null) {
            return;
        }

        HologramRenderer renderer = this.renderer();

        if (renderer == null) {
            return;
        }

        this.anchor = location.clone();
        this.handle = this.spawnHandle(location, renderer, this.toSpec());

        if (this.clickable) {
            LineGeometry.Hitbox box = LineGeometry.hitbox(this, this.anchor, this.billboard());

            this.hitbox = renderer.spawnHitbox(box.getLocation(), box.getWidth(), box.getHeight());

            if (this.hitbox != null) {
                Kiban.getInstance().getModule(EntityModule.class).getHologramInteractions().registerHitbox(this.hitbox.getEntityId(), this);
            }
        }
    }

    public void teleport(Location location) {
        if (!this.isSpawned()) {
            return;
        }

        this.anchor = location.clone();
        this.handle.teleport(location);

        this.fitHitbox();
    }

    public void showTo(Player player) {
        if (!this.isSpawned()) {
            return;
        }

        this.handle.showTo(player);

        if (this.hitbox != null) {
            this.hitbox.showTo(player);
        }

        Kiban.getInstance().getModule(EntityModule.class).getHologramInteractions().release(player, this, true);
    }

    public void hideFrom(Player player) {
        Kiban.getInstance().getModule(EntityModule.class).getHologramInteractions().release(player, this, false);

        if (!this.isSpawned()) {
            return;
        }

        this.handle.hideFrom(player);

        if (this.hitbox != null) {
            this.hitbox.hideFrom(player);
        }
    }

    public void applyToHandle() {
        if (!this.isSpawned()) {
            return;
        }

        HologramRenderer renderer = this.renderer();

        if (renderer == null) {
            return;
        }

        this.applyHandle(this.handle, renderer, this.toSpec());
        this.fitHitbox();
    }

    public void despawn() {
        Kiban.getInstance().getModule(EntityModule.class).getHologramInteractions().forget(this);

        if (this.handle != null) {
            this.handle.remove();
            this.handle = null;
        }

        if (this.hitbox != null) {
            Kiban.getInstance().getModule(EntityModule.class).getHologramInteractions().unregisterHitbox(this.hitbox.getEntityId());

            this.hitbox.remove();
            this.hitbox = null;
        }
    }

    private void fitHitbox() {
        HologramRenderer renderer = this.renderer();

        if (this.hitbox == null || !this.hitbox.isValid() || this.anchor == null || renderer == null) {
            return;
        }

        LineGeometry.Hitbox box = LineGeometry.hitbox(this, this.anchor, this.billboard());

        renderer.applyHitbox(this.hitbox, box.getWidth(), box.getHeight());

        this.hitbox.teleport(box.getLocation());
    }

    protected HologramRenderer renderer() {
        return Kiban.getAI() == null ? null : Kiban.getAI().getEntityAI().getHologramRenderer();
    }

    protected Billboard billboard() {
        return this.parent != null && this.parent.getBillboard() != null ? this.parent.getBillboard() : Billboard.CENTER;
    }

    protected LineSpec toSpec() {
        return this.transformSpec();
    }

    protected LineSpec transformSpec() {
        LineSpec spec = new LineSpec();

        spec.setScaleX(this.scaleX);
        spec.setScaleY(this.scaleY);
        spec.setScaleZ(this.scaleZ);

        spec.setRotX(this.rotX);
        spec.setRotY(this.rotY);
        spec.setRotZ(this.rotZ);

        spec.setTransX(this.transX);
        spec.setTransY(this.transY);
        spec.setTransZ(this.transZ);

        spec.setCenterOffset((float) this.centerOffset());

        spec.setBillboard(this.billboard());
        spec.setViewRange(this.parent != null ? this.parent.getViewRange() : 1.0f);
        spec.setBackgroundColor(this.parent != null ? this.parent.getBackgroundColor() : null);

        return spec;
    }

    protected abstract LineHandle spawnHandle(Location location, HologramRenderer renderer, LineSpec spec);

    protected abstract void applyHandle(LineHandle handle, HologramRenderer renderer, LineSpec spec);

    protected void changed() {
        if (this.parent != null) {
            this.parent.lineChanged(this);
        }

        this.resyncHoverLater();
    }

    public void hoverEnter(Player player) {
        if (this.growOnHover) {
            this.sendHover(player, this.hoverScale);
        }
    }

    public void hoverExit(Player player) {
        if (this.growOnHover) {
            this.sendHover(player, 1f);
        }
    }

    private void sendHover(Player player, float factor) {
        LineHandle handle = this.handle;
        HologramRenderer renderer = this.renderer();

        if (handle == null || renderer == null) {
            return;
        }

        renderer.sendHover(handle, player, this.transformSpec(), factor, HOVER_TICKS);
    }

    private void resyncHoverLater() {
        if (!Kiban.getInstance().getModule(EntityModule.class).getHologramInteractions().isTargeted(this)) {
            return;
        }

        Bukkit.getServer().getScheduler().runTaskLater(Kiban.getInstance(), () -> {
            for (Player player : Kiban.getInstance().getModule(EntityModule.class).getHologramInteractions().targeting(this)) {
                this.sendHover(player, this.growOnHover ? this.hoverScale : 1f);
            }
        }, 2L);
    }

    public void click(Player player, EntityInteractAction action) {
        for (String command : this.clickCommands) {
            player.chat("/" + command.replace("{player}", player.getName()));
        }

        if (this.clickAction != null) {
            this.clickAction.onClick(player, action);
        }
    }

    public boolean isInteractive() {
        return this.clickable || this.growOnHover;
    }

    public abstract double approximateWidth();

    public abstract double centerOffset();

    public Quaternionf leftRotation() {
        return new Quaternionf().rotationYXZ(
                (float) Math.toRadians(this.rotY),
                (float) Math.toRadians(this.rotX),
                (float) Math.toRadians(this.rotZ));
    }

    public void setScale(float scale) {
        this.setScale(scale, scale, scale);
    }

    public void setScale(float x, float y, float z) {
        this.scaleX = x;
        this.scaleY = y;
        this.scaleZ = z;

        this.changed();
    }

    public void setRotation(float x, float y, float z) {
        this.rotX = x;
        this.rotY = y;
        this.rotZ = z;

        this.changed();
    }

    public void setPitch(float x) {
        this.setRotation(x, this.rotY, this.rotZ);
    }

    public void setYaw(float y) {
        this.setRotation(this.rotX, y, this.rotZ);
    }

    public boolean isFlat() {
        return Math.abs(this.rotX - 90f) < 0.01f;
    }

    public void setFlat(boolean flat) {
        this.setPitch(flat ? 90f : 0f);
    }

    public void setTranslation(float x, float y, float z) {
        this.transX = x;
        this.transY = y;
        this.transZ = z;

        this.changed();
    }

    public void setClickable(boolean clickable) {
        if (this.clickable == clickable) {
            return;
        }

        this.clickable = clickable;

        if (this.parent != null) {
            this.parent.rerender();
        }
    }

    public void onClick(HologramClickAction action) {
        this.clickAction = action;

        if (action != null) {
            this.setClickable(true);
        }
    }

    public void setClickCommands(List<String> commands) {
        this.clickCommands = commands == null ? new ArrayList<>() : new ArrayList<>(commands);
        this.saved();
    }

    public void addClickCommand(String command) {
        this.clickCommands.add(command);
        this.saved();
    }

    public void removeClickCommand(int index) {
        if (index < 0 || index >= this.clickCommands.size()) {
            return;
        }

        this.clickCommands.remove(index);

        this.saved();
    }

    public void setGrowOnHover(boolean growOnHover) {
        this.growOnHover = growOnHover;
        this.changed();
    }

    public void setHoverScale(float hoverScale) {
        this.hoverScale = hoverScale > 0f ? hoverScale : DEFAULT_HOVER_SCALE;
        this.changed();
    }

    private void saved() {
        if (this.parent != null) {
            this.parent.flagForSave();
        }
    }

    public abstract double approximateHeight();
}
