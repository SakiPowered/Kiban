package gg.saki.kiban.entity;

import gg.saki.kiban.entity.animation.EntityAnimation;
import gg.saki.kiban.entity.type.hologram.interact.HologramInteractions;
import gg.saki.kiban.skin.SkinRegistry;
import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.format.NamedTextColor;
import com.github.retrooper.packetevents.PacketEvents;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.module.data.KibanModule;
import gg.saki.kiban.entity.animation.type.AtomAnimation;
import gg.saki.kiban.entity.animation.type.AuraAnimation;
import gg.saki.kiban.entity.animation.type.CrownAnimation;
import gg.saki.kiban.entity.animation.type.HaloAnimation;
import gg.saki.kiban.entity.animation.type.HelixAnimation;
import gg.saki.kiban.entity.animation.type.PulseAnimation;
import gg.saki.kiban.entity.animation.type.RingsAnimation;
import gg.saki.kiban.entity.animation.type.VortexAnimation;
import gg.saki.kiban.entity.animation.type.WingsAnimation;
import gg.saki.kiban.entity.listener.EntityListener;
import gg.saki.kiban.entity.listener.EntityPacketListener;
import gg.saki.kiban.entity.storage.FlatFileEntityStorage;
import gg.saki.kiban.entity.thread.EntityThread;
import gg.saki.kiban.entity.type.hologram.Hologram;
import gg.saki.kiban.entity.type.hologram.adapter.HologramAdapter;
import gg.saki.kiban.entity.type.hologram.interact.HologramInteractListener;
import gg.saki.kiban.entity.type.hologram.line.HologramLine;
import gg.saki.kiban.entity.type.hologram.line.type.HologramItemLine;
import gg.saki.kiban.entity.type.hologram.line.type.HologramTextLine;
import gg.saki.kiban.entity.type.npc.NPC;
import gg.saki.kiban.gson.GsonUtil;
import gg.saki.kiban.util.item.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @author ROH0N
 */
public class EntityModule extends KibanModule<Kiban> {

    private final Set<Entity> entities = ConcurrentHashMap.newKeySet();
    private final Map<Integer, Entity> entitiesById = new ConcurrentHashMap<>();
    private final Map<UUID, Entity> entitiesByUuid = new ConcurrentHashMap<>();
    private final Map<String, Entity> entitiesByName = new ConcurrentHashMap<>();

    private final Map<String, EntityAnimation> animations = new HashMap<>();
    @Getter private final HologramInteractions hologramInteractions = new HologramInteractions();
    @Getter private final SkinRegistry skinRegistry = new SkinRegistry();

    @Getter private final List<HologramAdapter> adapters = new ArrayList<>();
    @Setter private EntityStorage storage;

    private EntityThread entityThread = new EntityThread();

    @Override
    public void onEnable(Kiban kiban) {
        GsonUtil.addToPolymorphic(Entity.class, NPC.class, "NPC");
        GsonUtil.addToPolymorphic(Entity.class, Hologram.class, "HOLOGRAM");

        GsonUtil.addToPolymorphic(HologramLine.class, HologramTextLine.class, "TEXT");
        GsonUtil.addToPolymorphic(HologramLine.class, HologramItemLine.class, "ITEM");

        this.storage = new FlatFileEntityStorage(kiban);

        for (NamedTextColor color : NamedTextColor.NAMES.values()) {
            this.registerAnimation(new RingsAnimation(color));
            this.registerAnimation(new HelixAnimation(color));
            this.registerAnimation(new HaloAnimation(color));
            this.registerAnimation(new VortexAnimation(color));
            this.registerAnimation(new PulseAnimation(color));
            this.registerAnimation(new AtomAnimation(color));
            this.registerAnimation(new CrownAnimation(color));
            this.registerAnimation(new AuraAnimation(color));
            this.registerAnimation(new WingsAnimation(color));
        }

        Bukkit.getServer().getScheduler().runTaskLaterAsynchronously(kiban, () -> {
            this.storage.findAll().forEach(entity -> {
                if (entity instanceof NPC) {
                    NPC npc = (NPC) entity;
                    npc.getHologram().setParent(npc.getId());
                }

                this.register(entity);
            });

            kiban.getLogger().info("[Entities] Loaded " + this.entitiesById.size() + " " + (this.entitiesById.size() == 1 ? "entity" : "entities") + " to memory from " + this.storage.getName() + ".");
        }, 20L);

        EntityPacketListener packetListener = new EntityPacketListener();
        kiban.getServer().getPluginManager().registerEvents(packetListener, kiban);
        PacketEvents.getAPI().getEventManager().registerListener(packetListener);

        this.entityThread.setupDamageTickTask();
        this.entityThread.start();
    }

    public void destroy(Entity entity) {
        entity.onRemove();

        this.entities.remove(entity);
        this.entitiesById.remove(entity.getId());
        this.entitiesByUuid.remove(entity.getUuid());
        this.entitiesByName.remove(entity.getName().toLowerCase());

        if (!entity.isPersistent()) {
            return;
        }

        Bukkit.getServer().getScheduler().runTaskAsynchronously(Kiban.getInstance(), () -> {
            this.storage.deleteById(entity);
        });
    }

    public void register(Entity entity) {
        this.entities.add(entity);
        this.entitiesById.put(entity.getId(), entity);
        this.entitiesByUuid.put(entity.getUuid(), entity);
        this.entitiesByName.put(entity.getName().toLowerCase(), entity);

        entity.setViewers(new CopyOnWriteArrayList<>());
        entity.setDistanceCache(new ConcurrentHashMap<>());
        entity.setSelfHandledViewers(new ArrayList<>());

        entity.setMoveItem(ItemBuilder.of(Entity.MOVE_ITEM_TYPE)
                .name(Entity.MOVE_ITEM_NAME)
                .lore(Entity.MOVE_ITEM_LORE_KEY + (entity.getParent() != null ? entity.getParent() : entity.getId()))
                .build());

        entity.init();
        entity.setInitialized(true);
    }

    public void registerAnimation(EntityAnimation animation) {
        this.animations.put(animation.getName(), animation);
    }

    public List<EntityAnimation> getAllAnimations() {
        return new ArrayList<>(this.animations.values());
    }

    public EntityAnimation getAnimationByName(String name) {
        return this.animations.get(name);
    }

    public void registerType(Class<? extends Entity> clazz, String label) {
        GsonUtil.addToPolymorphic(Entity.class, clazz, label);
    }

    public Set<Entity> getAllEntities() {
        return this.entities;
    }

    public Entity getEntityById(int id) {
        return this.entitiesById.get(id);
    }

    public Entity getEntityByUuid(UUID uuid) {
        return this.entitiesByUuid.get(uuid);
    }

    public Entity getEntityByName(String name) {
        return this.entitiesByName.get(name.toLowerCase());
    }

    public void addAdapter(HologramAdapter adapter) {
        this.adapters.add(adapter);
    }

    @Override
    public void onDisable(Kiban kiban) {
        Entity[] array = this.entitiesById.values().stream()
                .filter(it -> it.isPersistent() && it.isUpdateRequired())
                .toArray(Entity[]::new);

        int count = 0;

        for (Entity entity : array) {
            this.storage.updateById(entity);
            count++;
        }

        for (Entity entity : this.entitiesById.values()) {
            entity.onRemove();
        }

        kiban.getLogger().info("[Entities] Wrote " + count + " " + (count == 1 ? "entity" : "entities") + " to " + this.storage.getName() + ".");
        this.entityThread.interrupt();
    }

    @Override
    public List<Listener> getListeners() {
        List<Listener> toReturn = new ArrayList<>();

        toReturn.add(new EntityListener());
        toReturn.add(new HologramInteractListener());

        return toReturn;
    }
}
