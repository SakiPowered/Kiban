package gg.saki.kiban.util.bukkit;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import lombok.experimental.UtilityClass;
import sun.misc.Unsafe;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.UUID;

/**
 * @author ROH0N
 */
@UtilityClass
public class GameProfiles {

    private final Constructor<GameProfile> PROFILE_CTOR_WITH_MAP = resolveProfileCtorWithMap();
    private final Constructor<PropertyMap> PROPERTY_MAP_CTOR_MULTIMAP = resolvePropertyMapCtorMultimap();
    private final Constructor<PropertyMap> PROPERTY_MAP_CTOR_NO_ARG = resolvePropertyMapCtorNoArg();

    private final Field PROPERTY_MAP_DELEGATE_FIELD = resolvePropertyMapDelegateField();
    private final Unsafe UNSAFE = resolveUnsafe();
    private final long PROPERTY_MAP_DELEGATE_OFFSET =
            (PROPERTY_MAP_DELEGATE_FIELD != null && UNSAFE != null)
                    ? UNSAFE.objectFieldOffset(PROPERTY_MAP_DELEGATE_FIELD)
                    : -1L;

    private final Method PROFILE_PROPERTIES = accessor(GameProfile.class, "properties", "getProperties");
    private final Method PROFILE_ID = accessor(GameProfile.class, "id", "getId");
    private final Method PROFILE_NAME = accessor(GameProfile.class, "name", "getName");

    private final Method PROPERTY_VALUE = accessor(Property.class, "value", "getValue");
    private final Method PROPERTY_SIGNATURE = accessor(Property.class, "signature", "getSignature");
    private final Method PROPERTY_NAME = accessor(Property.class, "name", "getName");

    private Method accessor(Class<?> owner, String... candidates) {
        for (String candidate : candidates) {
            try {
                Method method = owner.getMethod(candidate);

                method.setAccessible(true);

                return method;
            } catch (NoSuchMethodException ignored) {
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private <T> T invoke(Method method, Object target) {
        if (method == null || target == null) {
            return null;
        }

        try {
            return (T) method.invoke(target);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    public PropertyMap properties(GameProfile profile) {
        return invoke(PROFILE_PROPERTIES, profile);
    }

    public UUID id(GameProfile profile) {
        return invoke(PROFILE_ID, profile);
    }

    public String name(GameProfile profile) {
        return invoke(PROFILE_NAME, profile);
    }

    public String value(Property property) {
        return invoke(PROPERTY_VALUE, property);
    }

    public String signature(Property property) {
        return invoke(PROPERTY_SIGNATURE, property);
    }

    public String name(Property property) {
        return invoke(PROPERTY_NAME, property);
    }

    public boolean hasSignature(Property property) {
        return property != null && signature(property) != null;
    }

    private Constructor<GameProfile> resolveProfileCtorWithMap() {
        try {
            return GameProfile.class.getConstructor(UUID.class, String.class, PropertyMap.class);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    private Constructor<PropertyMap> resolvePropertyMapCtorMultimap() {
        try {
            return PropertyMap.class.getConstructor(Multimap.class);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    private Constructor<PropertyMap> resolvePropertyMapCtorNoArg() {
        try {
            return PropertyMap.class.getConstructor();
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    private Field resolvePropertyMapDelegateField() {
        for (String name : new String[]{"properties", "delegate"}) {
            try {
                Field f = PropertyMap.class.getDeclaredField(name);

                f.setAccessible(true);

                return f;
            } catch (NoSuchFieldException ignored) {
            }
        }
        return null;
    }

    private Unsafe resolveUnsafe() {
        try {
            Field f = Unsafe.class.getDeclaredField("theUnsafe");

            f.setAccessible(true);

            return (Unsafe) f.get(null);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    public GameProfile create(UUID uuid, String name) {
        if (PROFILE_CTOR_WITH_MAP != null) {
            try {
                return PROFILE_CTOR_WITH_MAP.newInstance(uuid, name, mutablePropertyMap());
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return new GameProfile(uuid, name);
    }

    public PropertyMap mutablePropertyMap() {
        PropertyMap pm = null;

        if (PROPERTY_MAP_CTOR_MULTIMAP != null) {
            try {
                pm = PROPERTY_MAP_CTOR_MULTIMAP.newInstance(LinkedHashMultimap.create());
            } catch (ReflectiveOperationException ignored) {
            }
        }

        if (pm == null && PROPERTY_MAP_CTOR_NO_ARG != null) {
            try {
                pm = PROPERTY_MAP_CTOR_NO_ARG.newInstance();
            } catch (ReflectiveOperationException ignored) {
            }
        }

        if (pm == null) {
            throw new IllegalStateException("No usable PropertyMap constructor — authlib layout changed again.");
        }

        if (PROPERTY_MAP_DELEGATE_OFFSET >= 0) {
            UNSAFE.putObject(pm, PROPERTY_MAP_DELEGATE_OFFSET, LinkedHashMultimap.create());
        } else if (PROPERTY_MAP_DELEGATE_FIELD != null) {
            try {
                PROPERTY_MAP_DELEGATE_FIELD.set(pm, LinkedHashMultimap.create());
            } catch (IllegalAccessException ignored) {
            }
        }
        return pm;
    }
}
