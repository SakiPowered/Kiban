package gg.saki.kiban.gson;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.TypeAdapter;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import gg.saki.kiban.gson.adapter.AtomicIntegerAdapter;
import gg.saki.kiban.gson.adapter.DurationAdapter;
import gg.saki.kiban.gson.adapter.InstantAdapter;
import gg.saki.kiban.gson.adapter.LocalDateTimeAdapter;
import gg.saki.kiban.gson.adapter.UUIDAdapter;
import lombok.experimental.UtilityClass;

import java.io.IOException;
import java.lang.reflect.ParameterizedType;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

/**
 * @author ROH0N
 */
@UtilityClass
public class GsonUtil {

    private final GsonBuilder builder = new GsonBuilder()
            .registerTypeAdapter(UUID.class, new UUIDAdapter())
            .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
            .registerTypeAdapter(Duration.class, new DurationAdapter())
            .registerTypeAdapter(Instant.class, new InstantAdapter())
            .registerTypeAdapter(AtomicInteger.class, new AtomicIntegerAdapter())
            .enableComplexMapKeySerialization();

    public Gson instance = builder.create();

    public void rebuild(Consumer<GsonBuilder> use) {
        use.accept(builder);
        instance = builder.create();
    }

    private final Map<Class<?>, PolymorphicAdapter<?>> adapters = new ConcurrentHashMap<>();

    public <T> void addToPolymorphic(Class<T> baseClass, Class<? extends T> subType, String label) {
        PolymorphicAdapter<T> adapter = (PolymorphicAdapter<T>) adapters.computeIfAbsent(baseClass, k -> {
            PolymorphicAdapter<T> newAdapter = new PolymorphicAdapter<>(baseClass, "type");
            builder.registerTypeAdapterFactory(newAdapter);
            return newAdapter;
        });

        adapter.registerSubtype(subType, label);
        instance = builder.create();
    }
    public boolean isJsonObject(String value) {

        if (value.length() < 2) {
            return false;
        }

        return value.charAt(0) == '{' && value.charAt(value.length() - 1) == '}';
    }

    public final ParameterizedType LIST_STRING_TYPE = (ParameterizedType) TypeToken.getParameterized(List.class, String.class).getType();
    public final ParameterizedType STRING_TO_ANY_MAP_TYPE = (ParameterizedType) TypeToken.getParameterized(Map.class, String.class, Object.class).getType();
    public final String PRETTY_PRINT_INDENT = "    ";

    public static class PolymorphicAdapter<T> implements TypeAdapterFactory {

        private final Class<T> baseClass;
        private final String typeFieldName;
        private final Map<String, Class<? extends T>> labelToSubtype = new ConcurrentHashMap<>();
        private final Map<Class<? extends T>, String> subtypeToLabel = new ConcurrentHashMap<>();

        public PolymorphicAdapter(Class<T> baseClass, String typeFieldName) {
            this.baseClass = baseClass;
            this.typeFieldName = typeFieldName;
        }

        public void registerSubtype(Class<? extends T> subType, String label) {
            this.labelToSubtype.put(label, subType);
            this.subtypeToLabel.put(subType, label);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <R> TypeAdapter<R> create(Gson gson, TypeToken<R> type) {
            if (!this.baseClass.isAssignableFrom(type.getRawType())) {
                return null;
            }

            Map<Class<?>, TypeAdapter<?>> delegateAdapters = new ConcurrentHashMap<>();
            for (Class<? extends T> subType : this.subtypeToLabel.keySet()) {
                delegateAdapters.put(subType, gson.getDelegateAdapter(this, TypeToken.get(subType)));
            }

            return new TypeAdapter<R>() {
                @Override
                @SuppressWarnings("unchecked")
                public void write(JsonWriter out, R value) throws IOException {
                    if (value == null) {
                        out.nullValue();
                        return;
                    }

                    Class<?> srcType = value.getClass();
                    String label = PolymorphicAdapter.this.subtypeToLabel.get(srcType);
                    TypeAdapter<R> delegate = (TypeAdapter<R>) delegateAdapters.get(srcType);

                    if (delegate == null) {
                        gson.getDelegateAdapter(PolymorphicAdapter.this, TypeToken.get((Class<R>) srcType))
                                .write(out, value);
                        return;
                    }

                    JsonObject jsonObject = delegate.toJsonTree(value).getAsJsonObject();
                    if (label != null) {
                        jsonObject.addProperty(PolymorphicAdapter.this.typeFieldName, label);
                    }

                    out.beginObject();
                    out.name(PolymorphicAdapter.this.typeFieldName);
                    out.value(label);
                    for (Map.Entry<String, JsonElement> entry : jsonObject.entrySet()) {
                        if (!entry.getKey().equals(PolymorphicAdapter.this.typeFieldName)) {
                            out.name(entry.getKey());
                            gson.toJson(entry.getValue(), out);
                        }
                    }
                    out.endObject();
                }

                @Override
                @SuppressWarnings("unchecked")
                public R read(JsonReader in) throws IOException {
                    JsonElement element = JsonParser.parseReader(in);
                    if (element.isJsonNull()) {
                        return null;
                    }

                    JsonObject jsonObject = element.getAsJsonObject();
                    JsonElement labelElement = jsonObject.get(PolymorphicAdapter.this.typeFieldName);

                    if (labelElement == null) {
                        throw new JsonParseException("Missing type field: " + PolymorphicAdapter.this.typeFieldName);
                    }

                    String label = labelElement.getAsString();
                    Class<? extends T> subType = PolymorphicAdapter.this.labelToSubtype.get(label);

                    if (subType == null) {
                        throw new JsonParseException("Unknown subtype: " + label);
                    }

                    TypeAdapter<R> delegate = (TypeAdapter<R>) delegateAdapters.get(subType);
                    return delegate.fromJsonTree(jsonObject);
                }
            };
        }
    }
}
