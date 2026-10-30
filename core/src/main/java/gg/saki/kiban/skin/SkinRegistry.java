package gg.saki.kiban.skin;

import lombok.experimental.UtilityClass;

import java.util.HashSet;
import java.util.Set;

@UtilityClass
public final class SkinRegistry {

    private final HashSet<Skin> skins = new HashSet<>();

    public void remove(Skin skin) {
        skins.remove(skin);
    }

    public void register(Skin skin) {
        skins.add(skin);
    }

    public Set<Skin> getAllSkins() {
        return skins;
    }

}