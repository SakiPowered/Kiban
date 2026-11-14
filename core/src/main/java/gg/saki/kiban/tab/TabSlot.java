package gg.saki.kiban.tab;

import gg.saki.kiban.util.bukkit.GameProfiles;
import gg.saki.kiban.util.bukkit.NMSUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.bukkit.entity.Player;
import com.mojang.authlib.properties.Property;

/**
 * @author ROH0N
 */
@Data
@AllArgsConstructor
public class TabSlot {

    private Integer ping;
    private String text;
    private TabSkins.TabSkin skin;

    public static final TabSlot EMPTY_SLOT = new TabSlot();

    public static final int FILLER_WIDTH = 34;

    public TabSlot() {
        this(null, "", TabSkins.DARK_GRAY);
    }

    public TabSlot(String text) {
        this(null, text, TabSkins.DARK_GRAY);
    }

    public TabSlot text(String text) {
        this.text = text;
        return this;
    }

    public TabSlot ping(int ping) {
        this.ping = ping;
        return this;
    }

    public TabSlot ping(TabLatency latency) {
        this.ping = latency.getValue();
        return this;
    }

    public TabSlot skin(TabSkins.TabSkin skin) {
        this.skin = skin;
        return this;
    }

    public TabSlot skin(Player player) {
        Property properties = GameProfiles.properties(NMSUtil.getGameProfile(player)).get("textures").iterator().next();

        this.skin = new TabSkins.TabSkin(GameProfiles.value(properties), GameProfiles.signature(properties));

        return this;
    }
}
