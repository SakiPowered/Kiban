package gg.saki.kiban.entity.animation;

import lombok.experimental.UtilityClass;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@UtilityClass
public final class EntityAnimationRegistry {

    private final Map<String, EntityAnimation> animations = new HashMap<>();

    public void register(EntityAnimation animation) {
        animations.put(animation.getName(), animation);
    }

    public List<EntityAnimation> getAllAnimations() {
        return new ArrayList<>(animations.values());
    }

    public EntityAnimation getAnimationByName(String name) {
        return animations.get(name);
    }

}
