package gg.saki.kiban.skin;


import java.util.HashSet;
import java.util.Set;

/**
 * @author ROH0N
 */
public class SkinRegistry {

    private final Set<Skin> skins = new HashSet<>();

    public void remove(Skin skin) {
        this.skins.remove(skin);
    }

    public void register(Skin skin) {
        this.skins.add(skin);
    }

    public Set<Skin> getAllSkins() {
        return this.skins;
    }

}