package gg.saki.kiban.tab.impl;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import gg.saki.kiban.tab.TabEntry;
import gg.saki.kiban.tab.TabSkins;
import gg.saki.kiban.util.LanguageUtil;
import gg.saki.kiban.util.bukkit.GameProfiles;

import java.util.UUID;

public class TabEntry18 implements TabEntry, Cloneable {

    public static final String LAST_ENTRY_NAME = "" + LanguageUtil.STANDARD[3] + LanguageUtil.STANDARD[19];

    private int x;
    private int y;
    private String text;
    private int ping;
    private TabSkins.TabSkin skin;

    private final String name;
    private final GameProfile profile;

    public TabEntry18(int x, int y, String text, int ping, TabSkins.TabSkin skin) {
        this.x = x;
        this.y = y;
        this.text = text;
        this.ping = ping;
        this.skin = (skin != null) ? skin : TabSkins.DARK_GRAY;

        this.name = "" + LanguageUtil.STANDARD[this.x] + LanguageUtil.STANDARD[this.y];
        this.profile = GameProfiles.create(UUID.randomUUID(), this.name);

        applySkinProperty();
    }

    public TabEntry18(int x, int y, String text, int ping) {
        this(x, y, text, ping, TabSkins.DARK_GRAY);
    }

    @Override
    public int getX() {
        return this.x;
    }

    @Override
    public void setX(int x) {
        this.x = x;
    }

    @Override
    public int getY() {
        return this.y;
    }

    @Override
    public void setY(int y) {
        this.y = y;
    }

    @Override
    public String getText() {
        return this.text;
    }

    @Override
    public void setText(String text) {
        this.text = text;
    }

    @Override
    public int getPing() {
        return this.ping;
    }

    @Override
    public void setPing(int ping) {
        this.ping = ping;
    }

    public TabSkins.TabSkin getSkin() {
        return this.skin;
    }

    public void setSkin(TabSkins.TabSkin skin) {
        this.skin = skin;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public GameProfile getProfile() {
        return this.profile;
    }

    @Override
    public TabEntry18 clone() {
        return new TabEntry18(this.x, this.y, this.text, this.ping, this.skin);
    }

    public void reset() {
        this.text = "";
        this.ping = 0;
        this.skin = TabSkins.DARK_GRAY;

        clearSkinProperty();
        applySkinProperty();
    }

    public void setSkinTexture(TabSkins.TabSkin skin) {
        this.skin = skin;
        clearSkinProperty();
        applySkinProperty();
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
