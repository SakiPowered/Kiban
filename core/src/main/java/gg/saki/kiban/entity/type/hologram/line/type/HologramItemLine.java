package gg.saki.kiban.entity.type.hologram.line.type;

import gg.saki.kiban.entity.type.hologram.line.HologramLine;
import lombok.Getter;
import lombok.NoArgsConstructor;
import gg.saki.kiban.entity.type.hologram.render.HologramRenderer;
import gg.saki.kiban.entity.type.hologram.render.ItemTransform;
import gg.saki.kiban.entity.type.hologram.render.LineHandle;
import gg.saki.kiban.entity.type.hologram.render.LineSpec;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

/**
 * @author ROH0N
 */
@Getter
@NoArgsConstructor
public class HologramItemLine extends HologramLine {

    private static final double ITEM_HEIGHT = 1.0;

    private ItemStack item;
    private ItemTransform itemTransform = ItemTransform.FIXED;

    public HologramItemLine(ItemStack item) {
        this.item = item;
    }

    @Override
    public void heal() {
        super.heal();

        if (this.itemTransform == null) {
            this.itemTransform = ItemTransform.FIXED;
        }
    }

    @Override
    protected LineHandle spawnHandle(Location location, HologramRenderer renderer, LineSpec spec) {
        return renderer.spawnItem(location, spec);
    }

    @Override
    protected void applyHandle(LineHandle handle, HologramRenderer renderer, LineSpec spec) {
        renderer.applyItem(handle, spec);
    }

    @Override
    protected LineSpec toSpec() {
        LineSpec spec = super.toSpec();

        spec.setItem(this.item);
        spec.setItemTransform(this.itemTransform != null ? this.itemTransform : ItemTransform.FIXED);

        return spec;
    }

    @Override
    public double approximateHeight() {
        return ITEM_HEIGHT * Math.max(0.01f, this.scaleY);
    }

    @Override
    public double approximateWidth() {
        return ITEM_HEIGHT * Math.max(0.01f, this.scaleX);
    }

    @Override
    public double centerOffset() {
        return 0.0;
    }

    public void setItem(ItemStack item) {
        this.item = item;
        this.changed();
    }

    public void setItemTransform(ItemTransform itemTransform) {
        this.itemTransform = itemTransform;
        this.changed();
    }
}
