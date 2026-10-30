package gg.saki.kiban.entity;

import com.github.retrooper.packetevents.PacketEvents;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.module.KibanModule;
import gg.saki.kiban.entity.animation.EntityAnimation;
import gg.saki.kiban.entity.animation.EntityAnimationRegistry;
import gg.saki.kiban.entity.animation.gson.EntityAnimationAdapter;
import gg.saki.kiban.entity.animation.type.HelixAnimation;
import gg.saki.kiban.entity.animation.type.RingsAnimation;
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
import org.bukkit.ChatColor;
import org.bukkit.event.Listener;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class EntityModule extends KibanModule<Kiban> {

    private final Set<Entity> entities = ConcurrentHashMap.newKeySet();
    private final Map<Integer, Entity> entitiesById = new ConcurrentHashMap<>();
    private final Map<UUID, Entity> entitiesByUuid = new ConcurrentHashMap<>();
    private final Map<String, Entity> entitiesByName = new ConcurrentHashMap<>();

    private final List<HologramAdapter> adapters = new ArrayList<>();
    private EntityStorage storage;

    private EntityThread entityThread = new EntityThread();

    @Override
    public void onEnable(Kiban kiban) {
        GsonUtil.rebuild(it -> {
            it.registerTypeHierarchyAdapter(EntityAnimation.class, new EntityAnimationAdapter());
        });

        GsonUtil.addToPolymorphic(Entity.class, NPC.class, "NPC");
        GsonUtil.addToPolymorphic(Entity.class, Hologram.class, "HOLOGRAM");

        GsonUtil.addToPolymorphic(HologramLine.class, HologramTextLine.class, "TEXT");
        GsonUtil.addToPolymorphic(HologramLine.class, HologramItemLine.class, "ITEM");

        this.storage = new FlatFileEntityStorage(kiban);

        for (ChatColor color : ChatColor.values()) {
            if (color.isColor()) {
                EntityAnimationRegistry.register(new RingsAnimation(color));
                EntityAnimationRegistry.register(new HelixAnimation(color));
            }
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

    public List<HologramAdapter> getAdapters() {
        return this.adapters;
    }

    public void setStorage(EntityStorage storage) {
        this.storage = storage;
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
