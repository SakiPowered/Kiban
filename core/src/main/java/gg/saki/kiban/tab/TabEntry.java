package gg.saki.kiban.tab;

import com.mojang.authlib.GameProfile;

/**
 * @author ROH0N
 */
public interface TabEntry {

    int getX();
    void setX(int x);

    int getY();
    void setY(int y);

    int getPing();
    void setPing(int ping);

    String getText();
    void setText(String text);

    String getName();

    GameProfile getProfile();

    String SKIN_TEXTURE_KEY = "textures";

}
