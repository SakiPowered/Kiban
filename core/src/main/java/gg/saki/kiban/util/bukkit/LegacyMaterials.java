package gg.saki.kiban.util.bukkit;

import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.Material;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@UtilityClass
public class LegacyMaterials {

    public final boolean LEGACY = ServerVersion.isLegacy();

    private final Method GET_MATERIAL_INT = resolveStatic("getMaterial", int.class);
    private final Method MATCH_MATERIAL_LEGACY = resolveStatic("matchMaterial", String.class, boolean.class);

    private final Map<Integer, Material> LEGACY_BY_ID = buildLegacyIdCache();

    public Material fromLegacy(int id, int data) {
        Material legacy = byId(id);
        if (legacy == null) return null;
        return LEGACY ? legacy : flatten(legacy, data);
    }

    public Material fromLegacy(String legacyName, int data) {
        Material legacy = byName(legacyName);
        if (legacy == null) return null;
        return LEGACY ? legacy : flatten(legacy, data);
    }

    public Material byId(int id) {
        if (GET_MATERIAL_INT != null) {
            try {
                Object r = GET_MATERIAL_INT.invoke(null, id);
                if (r instanceof Material) return (Material) r;
            } catch (Throwable ignored) {
            }
        }
        return LEGACY_BY_ID.get(id);
    }

    public Material byName(String name) {
        if (name == null) return null;
        if (MATCH_MATERIAL_LEGACY != null) {
            try {
                Object r = MATCH_MATERIAL_LEGACY.invoke(null, name, true);
                if (r instanceof Material) return (Material) r;
            } catch (Throwable ignored) {
            }
        }
        try {
            return Material.valueOf("LEGACY_" + name.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    public Material flatten(Material legacy, int data) {
        if (legacy == null) return null;
        try {
            Object unsafe = Bukkit.class.getMethod("getUnsafe").invoke(null);
            if (unsafe != null && data > 0) {
                Method fromLegacy = unsafe.getClass().getMethod("fromLegacy", Material.class, byte.class);
                fromLegacy.setAccessible(true);
                Object r = fromLegacy.invoke(unsafe, legacy, (byte) data);
                if (r instanceof Material && r != Material.AIR) return (Material) r;
            }
            if (unsafe != null) {
                Method fromLegacy1 = unsafe.getClass().getMethod("fromLegacy", Material.class);
                fromLegacy1.setAccessible(true);
                Object r = fromLegacy1.invoke(unsafe, legacy);
                if (r instanceof Material && r != Material.AIR) return (Material) r;
            }
        } catch (Throwable ignored) {
        }
        return legacy;
    }

    private Map<Integer, Material> buildLegacyIdCache() {
        Map<Integer, Material> map = new HashMap<>();

        if (GET_MATERIAL_INT != null) {
            for (int id = 0; id <= 1024; id++) {
                try {
                    Object r = GET_MATERIAL_INT.invoke(null, id);
                    if (r instanceof Material) map.put(id, (Material) r);
                } catch (Throwable ignored) {
                }
            }
            if (!map.isEmpty()) return map;
        }

        Method getId = null;
        try {
            getId = Material.class.getMethod("getId");
        } catch (NoSuchMethodException ignored) {
        }
        if (getId != null) {
            for (Material material : Material.values()) {
                if (!material.name().startsWith("LEGACY_")) continue;
                try {
                    Object id = getId.invoke(material);
                    if (id instanceof Integer && (Integer) id > 0) {
                        map.put((Integer) id, material);
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return map;
    }

    private Method resolveStatic(String name, Class<?>... params) {
        try {
            Method m = Material.class.getMethod(name, params);
            return Modifier.isStatic(m.getModifiers()) ? m : null;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
