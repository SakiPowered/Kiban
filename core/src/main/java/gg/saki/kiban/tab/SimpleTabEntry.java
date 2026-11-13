package gg.saki.kiban.tab;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import gg.saki.kiban.util.LanguageUtil;
import gg.saki.kiban.util.bukkit.GameProfiles;

import lombok.Data;
import java.util.UUID;

/**
 * @author ROH0N
 */
@Data
public class SimpleTabEntry implements TabEntry, Cloneable {

    public static final String LAST_ENTRY_NAME = "" + LanguageUtil.STANDARD[3] + LanguageUtil.STANDARD[19];

    private int x;
    private int y;
    private String text;
    private int ping;
    private TabSkins.TabSkin skin;

    private final String name;
    private final GameProfile profile;

    public SimpleTabEntry(int x, int y, String text, int ping, TabSkins.TabSkin skin) {
        this.x = x;
        this.y = y;
        this.text = text;
        this.ping = ping;
        this.skin = (skin != null) ? skin : TabSkins.DARK_GRAY;

        this.name = "" + LanguageUtil.STANDARD[this.x] + LanguageUtil.STANDARD[this.y];
        this.profile = GameProfiles.create(UUID.randomUUID(), this.name);

        this.applySkinProperty();
    }

    public SimpleTabEntry(int x, int y, String text, int ping) {
        this(x, y, text, ping, TabSkins.DARK_GRAY);
    }

    @Override
    public SimpleTabEntry clone() {
        return new SimpleTabEntry(this.x, this.y, this.text, this.ping, this.skin);
    }

    public void reset() {
        this.text = "";
        this.ping = 0;
        this.skin = TabSkins.DARK_GRAY;

        this.clearSkinProperty();
        this.applySkinProperty();
    }

    public void setSkinTexture(TabSkins.TabSkin skin) {
        this.skin = skin;
        this.clearSkinProperty();
        this.applySkinProperty();
    }

    private void applySkinProperty() {
        String sig = this.skin.getSignature();
        GameProfiles.properties(this.profile).put(
                TabEntry.SKIN_TEXTURE_KEY,
                new Property(
                        TabEntry.SKIN_TEXTURE_KEY,
                        this.skin.getTexture(),
                        (sig == null || sig.isEmpty()) ? null : sig
                )
        );
    }

    private void clearSkinProperty() {
        GameProfiles.properties(this.profile).removeAll(TabEntry.SKIN_TEXTURE_KEY);
    }
}
