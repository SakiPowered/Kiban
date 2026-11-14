package gg.saki.kiban.entity.type.hologram.line.type;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.entity.EntityModule;
import gg.saki.kiban.entity.type.hologram.adapter.HologramAdapter;
import gg.saki.kiban.entity.type.hologram.line.HologramLine;
import gg.saki.kiban.util.bukkit.ChatUtil;
import lombok.Getter;
import lombok.NoArgsConstructor;
import gg.saki.kiban.entity.type.hologram.render.HologramRenderer;
import gg.saki.kiban.entity.type.hologram.render.LineHandle;
import gg.saki.kiban.entity.type.hologram.render.LineSpec;
import gg.saki.kiban.entity.type.hologram.render.TextAlignment;
import gg.saki.kiban.util.hologram.TextMetrics;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author ROH0N
 */
@Getter
@NoArgsConstructor
public class HologramTextLine extends HologramLine {

    private static final double TEXT_ROW_HEIGHT = 0.28;

    public static final int NO_WRAP_LINE_WIDTH = 10000;

    private String text = "";

    private TextAlignment alignment = TextAlignment.CENTER;

    private boolean shadowed = false;
    private boolean seeThrough = false;

    private int textOpacity = -1;
    private int lineWidth = NO_WRAP_LINE_WIDTH;

    private transient volatile int renderedWidth = -1;

    public HologramTextLine(String text) {
        this.text = text;
    }

    @Override
    public void heal() {
        super.heal();

        if (this.alignment == null) {
            this.alignment = TextAlignment.CENTER;
        }

        if (this.lineWidth <= 0 || this.lineWidth == 200) {
            this.lineWidth = NO_WRAP_LINE_WIDTH;
        }

        if (this.textOpacity == 0) {
            this.textOpacity = -1;
        }
    }

    @Override
    protected LineHandle spawnHandle(Location location, HologramRenderer renderer, LineSpec spec) {
        return renderer.spawnText(location, spec);
    }

    @Override
    protected void applyHandle(LineHandle handle, HologramRenderer renderer, LineSpec spec) {
        renderer.applyText(handle, spec);
    }

    @Override
    protected LineSpec toSpec() {
        LineSpec spec = super.toSpec();

        String rendered = this.isBlank()
                ? ""
                : ChatUtil.legacy(this.resolvePlaceholders(this.text != null ? this.text : ""));

        spec.setText(rendered);
        this.renderedWidth = TextMetrics.width(rendered);

        spec.setAlignment(this.alignment != null ? this.alignment : TextAlignment.CENTER);
        spec.setLineWidth(this.lineWidth);
        spec.setSeeThrough(this.seeThrough);
        spec.setShadowed(this.shadowed);
        spec.setTextOpacity(this.textOpacity);

        return spec;
    }

    @Override
    public double approximateHeight() {
        return TEXT_ROW_HEIGHT * this.rows() * Math.max(0.01f, this.scaleY);
    }

    @Override
    public double approximateWidth() {
        int pixels = this.renderedWidth >= 0 ? this.renderedWidth : TextMetrics.width(this.text);

        return (Math.min(pixels, this.lineWidth) + 2) * TextMetrics.BLOCKS_PER_PIXEL * Math.max(0.01f, this.scaleX);
    }

    @Override
    public double centerOffset() {
        return (this.rows() * TextMetrics.ROW_PIXELS - 1) / 2.0 * TextMetrics.BLOCKS_PER_PIXEL * Math.max(0.01f, this.scaleY);
    }

    private long rows() {
        return this.text == null || this.text.isEmpty() ? 1 : this.text.chars().filter(c -> c == '\n').count() + 1;
    }

    private String resolvePlaceholders(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }

        List<HologramAdapter> adapters = Kiban.getInstance().getModule(EntityModule.class).getAdapters();

        if (adapters.isEmpty()) {
            return input;
        }

        Player context = Bukkit.getOnlinePlayers().stream().findFirst().orElse(null);
        String result = input;

        for (HologramAdapter adapter : adapters) {
            Map<String, Object> map;

            try {
                map = adapter.resolve(context);
            } catch (Exception e) {
                continue;
            }

            if (map == null) {
                continue;
            }

            for (Map.Entry<String, Object> entry : map.entrySet()) {
                if (!result.toLowerCase().contains(entry.getKey().toLowerCase())) {
                    continue;
                }

                result = this.replaceIgnoreCase(result, entry.getKey(), String.valueOf(entry.getValue()));
            }
        }

        return result;
    }

    private String replaceIgnoreCase(String source, String target, String replacement) {
        return Pattern.compile(Pattern.quote(target), Pattern.CASE_INSENSITIVE)
                .matcher(source)
                .replaceAll(Matcher.quoteReplacement(replacement));
    }

    public boolean hasPlaceholders() {
        return this.text != null && (this.text.indexOf('{') >= 0 || this.text.indexOf('%') >= 0);
    }

    public boolean isBlank() {
        return this.text != null && (this.text.equals(" ") || this.text.equalsIgnoreCase("blank"));
    }

    public void setText(String text) {
        this.text = text;
        this.changed();
    }

    public void setAlignment(TextAlignment alignment) {
        this.alignment = alignment;
        this.changed();
    }

    public void setShadowed(boolean shadowed) {
        this.shadowed = shadowed;
        this.changed();
    }

    public void setSeeThrough(boolean seeThrough) {
        this.seeThrough = seeThrough;
        this.changed();
    }

    public void setTextOpacity(int textOpacity) {
        this.textOpacity = textOpacity;
        this.changed();
    }

    public void setLineWidth(int lineWidth) {
        this.lineWidth = lineWidth;
        this.changed();
    }
}
