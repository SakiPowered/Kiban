package gg.saki.kiban.gson.json;

import com.google.gson.Gson;
import gg.saki.kiban.gson.GsonUtil;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @author ROH0N
 */
public class JsonObject {

    private String json = "{}";
    private boolean jsonUpdateRequired = true;
    private boolean lastJsonUpdateNulls = false;

    public JsonObject() {
        this.entries = new LinkedHashMap<>();
    }

    public JsonObject(Map<?, ?> entries) {

        Map<String, Object> newEntries = new LinkedHashMap<>();

        for (Map.Entry<?, ?> entry : entries.entrySet()) {

            if (!(entry.getKey() instanceof String)) {
                continue;
            }

            newEntries.put((String) entry.getKey(), entry.getValue());
        }

        this.entries = newEntries;
    }

    private Map<String, Object> entries;

    public Map<String, Object> get() {
        return this.entries;
    }

    public void set(String key, Object value) {
        this.entries.put(key, value);
        this.jsonUpdateRequired = true;
    }

    public boolean containsKey(String key) {
        return this.entries.containsKey(key);
    }

    public Integer getInt(String key) {

        Object value = this.entries.get(key);

        if (value instanceof Double) {
            return ((Double) value).intValue();
        }

        return (value instanceof Integer) ? (Integer) value : null;
    }

    public Long getLong(String key) {

        Object value = this.entries.get(key);

        if (value instanceof Double) {
            return ((Double) value).longValue();
        }

        return (value instanceof Long) ? (Long) value : null;
    }

    public Float getFloat(String key) {
        Object value = this.entries.get(key);
        return (value instanceof Float) ? (Float) value : null;
    }

    public String getString(String key) {
        Object value = this.entries.get(key);
        return (value instanceof String) ? (String) value : null;
    }

    public Double getDouble(String key) {
        Object value = this.entries.get(key);
        return (value instanceof Double) ? (Double) value : null;
    }

    public Boolean getBoolean(String key) {
        Object value = this.entries.get(key);
        return (value instanceof Boolean) ? (Boolean) value : null;
    }

    public <T> T getAs(Class<? extends T> type) {
        return GsonUtil.instance.fromJson(this.toJson(GsonUtil.instance, false), type);
    }

    public <T> T getAs(String key, Class<? extends T> type) {
        return GsonUtil.instance.fromJson((String) this.entries.get(key), type);
    }

    public JsonObject getJsonObject(String key) {
        Object value = this.entries.get(key);
        if (value instanceof Map) {
            return new JsonObject((Map<?, ?>) value);
        } else if (value instanceof String) {
            String strValue = (String) value;
            if (GsonUtil.isJsonObject(strValue)) {

                JsonObject fromJson = fromJson(strValue);

                this.entries.put(key, fromJson.get());

                return fromJson;
            }
        }

        return new JsonObject();
    }

    public String toJson(Gson gson) {
        return this.toJson(gson, false);
    }

    public String toJson(Gson gson, boolean serializeNulls) {

        if (this.lastJsonUpdateNulls != serializeNulls) {
            this.lastJsonUpdateNulls = serializeNulls;
            this.jsonUpdateRequired = true;
        }

        if (this.jsonUpdateRequired) {
            this.json = gson.toJson(this.entries, GsonUtil.STRING_TO_ANY_MAP_TYPE);
        }

        return this.json;
    }

    public static JsonObject fromJson(String value) {
        return new JsonObject(GsonUtil.instance.fromJson(value, GsonUtil.STRING_TO_ANY_MAP_TYPE));
    }
}
