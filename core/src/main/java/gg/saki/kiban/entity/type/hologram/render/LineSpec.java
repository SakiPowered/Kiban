package gg.saki.kiban.entity.type.hologram.render;

import lombok.Data;
import org.bukkit.inventory.ItemStack;

/**
 * @author ROH0N
 */
@Data
public class LineSpec {

    private float scaleX = 1f;
    private float scaleY = 1f;
    private float scaleZ = 1f;

    private float rotX;
    private float rotY;
    private float rotZ;

    private float transX;
    private float transY;
    private float transZ;

    private float centerOffset;

    private Billboard billboard = Billboard.CENTER;
    private float viewRange = 1.0f;
    private Integer backgroundColor;

    private String text = "";
    private TextAlignment alignment = TextAlignment.CENTER;
    private boolean shadowed;
    private boolean seeThrough;
    private int textOpacity = -1;
    private int lineWidth;

    private ItemStack item;
    private ItemTransform itemTransform = ItemTransform.FIXED;
}
