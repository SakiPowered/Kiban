package gg.saki.kiban.v1_21_R7.hologram;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.entity.type.hologram.render.HologramRenderer;
import gg.saki.kiban.entity.type.hologram.render.LineHandle;
import gg.saki.kiban.entity.type.hologram.render.LineSpec;
import gg.saki.kiban.v1_21_R7.util.DisplayHoverPacket;
import lombok.AllArgsConstructor;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * @author ROH0N
 */
public class DisplayHologramRenderer implements HologramRenderer {

    @Override
    public LineHandle spawnText(Location location, LineSpec spec) {
        return this.spawn(location, TextDisplay.class, spec, true);
    }

    @Override
    public LineHandle spawnItem(Location location, LineSpec spec) {
        return this.spawn(location, ItemDisplay.class, spec, false);
    }

    @Override
    public void applyText(LineHandle handle, LineSpec spec) {
        Display display = this.unwrap(handle);
        if (display == null) {
            return;
        }

        this.applyShared(display, spec);
        this.applyTextSpecific(display, spec);
    }

    @Override
    public void applyItem(LineHandle handle, LineSpec spec) {
        Display display = this.unwrap(handle);

        if (display == null) {
            return;
        }

        this.applyShared(display, spec);
        this.applyItemSpecific(display, spec);
    }

    @Override
    public LineHandle spawnHitbox(Location location, float width, float height) {
        if (location == null || location.getWorld() == null) {
            return null;
        }

        Interaction interaction = location.getWorld().spawn(location, Interaction.class, i -> {
            i.setVisibleByDefault(false);
            i.setPersistent(false);
            i.setResponsive(false);
            i.setInteractionWidth(width);
            i.setInteractionHeight(height);
        });

        return new EntityLineHandle(interaction);
    }

    @Override
    public void applyHitbox(LineHandle handle, float width, float height) {
        if (!(handle instanceof EntityLineHandle)) {
            return;
        }

        Entity entity = ((EntityLineHandle) handle).entity;

        if (!(entity instanceof Interaction) || !entity.isValid()) {
            return;
        }

        Interaction interaction = (Interaction) entity;

        interaction.setInteractionWidth(width);
        interaction.setInteractionHeight(height);
    }

    @Override
    public void sendHover(LineHandle handle, Player player, LineSpec spec, float factor, int ticks) {
        Display display = this.unwrap(handle);

        if (display == null) {
            return;
        }

        Vector3f recentre = this.leftRotation(spec).transform(new Vector3f(0f, -(factor - 1f) * spec.getCenterOffset(), 0f));
        Vector3f translation = new Vector3f(spec.getTransX(), spec.getTransY(), spec.getTransZ()).add(recentre);
        Vector3f scale = new Vector3f(spec.getScaleX(), spec.getScaleY(), spec.getScaleZ()).mul(factor);

        DisplayHoverPacket.send(player, display.getEntityId(), translation, scale, ticks);
    }

    private <T extends Display> LineHandle spawn(Location location, Class<T> type, LineSpec spec, boolean text) {
        if (location == null || location.getWorld() == null) {
            return null;
        }

        T display = location.getWorld().spawn(location, type, d -> {
            d.setVisibleByDefault(false);
            d.setPersistent(false);

            this.applyShared(d, spec);
            if (text) {
                this.applyTextSpecific(d, spec);
            } else {
                this.applyItemSpecific(d, spec);
            }
        });

        return new EntityLineHandle(display);
    }

    private void applyShared(Display display, LineSpec spec) {
        display.setBillboard(Display.Billboard.valueOf(spec.getBillboard().name()));
        display.setViewRange(spec.getViewRange());
        display.setTransformation(new Transformation(
                new Vector3f(spec.getTransX(), spec.getTransY(), spec.getTransZ()),
                this.leftRotation(spec),
                new Vector3f(spec.getScaleX(), spec.getScaleY(), spec.getScaleZ()),
                new Quaternionf()));
    }

    private Quaternionf leftRotation(LineSpec spec) {
        return new Quaternionf().rotationYXZ(
                (float) Math.toRadians(spec.getRotY()),
                (float) Math.toRadians(spec.getRotX()),
                (float) Math.toRadians(spec.getRotZ()));
    }

    private void applyTextSpecific(Display display, LineSpec spec) {
        if (!(display instanceof TextDisplay)) {
            return;
        }

        TextDisplay td = (TextDisplay) display;
        Integer background = spec.getBackgroundColor();

        td.setText(spec.getText() != null ? spec.getText() : "");
        td.setAlignment(TextDisplay.TextAlignment.valueOf(spec.getAlignment().name()));
        td.setLineWidth(spec.getLineWidth());
        td.setSeeThrough(spec.isSeeThrough());
        td.setShadowed(spec.isShadowed());
        td.setTextOpacity((byte) spec.getTextOpacity());
        td.setBackgroundColor(background == null
                ? Color.fromARGB(0, 0, 0, 0)
                : Color.fromARGB(background));
    }

    private void applyItemSpecific(Display display, LineSpec spec) {
        if (!(display instanceof ItemDisplay)) {
            return;
        }

        ItemDisplay id = (ItemDisplay) display;

        id.setItemStack(spec.getItem());
        id.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.valueOf(spec.getItemTransform().name()));
    }

    private Display unwrap(LineHandle handle) {
        if (!(handle instanceof EntityLineHandle)) {
            return null;
        }

        Entity entity = ((EntityLineHandle) handle).entity;

        return entity instanceof Display && entity.isValid() ? (Display) entity : null;
    }

    @AllArgsConstructor
    private static class EntityLineHandle implements LineHandle {

        private final Entity entity;

        @Override
        public boolean isValid() {
            return this.entity != null && this.entity.isValid();
        }

        @Override
        public int getEntityId() {
            return this.entity != null ? this.entity.getEntityId() : -1;
        }

        @Override
        public void teleport(Location location) {
            if (this.isValid()) {
                this.entity.teleport(location);
            }
        }

        @Override
        public void showTo(Player player) {
            if (this.isValid()) {
                player.showEntity(Kiban.getInstance(), this.entity);
            }
        }

        @Override
        public void hideFrom(Player player) {
            if (this.isValid()) {
                player.hideEntity(Kiban.getInstance(), this.entity);
            }
        }

        @Override
        public void remove() {
            if (this.entity != null) {
                this.entity.remove();
            }
        }
    }
}
