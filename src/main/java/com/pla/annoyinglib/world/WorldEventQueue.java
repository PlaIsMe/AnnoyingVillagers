package com.pla.annoyinglib.world;

import net.minecraft.core.HolderLookup;

import net.neoforged.neoforge.event.tick.LevelTickEvent;

import net.neoforged.fml.common.EventBusSubscriber;

import com.pla.annoyinglib.AnnoyingLib;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.UUID;

/** Registered, dimension-local countdowns. All queue operations run on the server thread. */
@EventBusSubscriber(modid = AnnoyingLib.MODID)
public final class WorldEventQueue extends SavedData {
    public interface Handler {
        /** Called on enqueue and at countdown milestones. Returning false cancels the entry. */
        boolean pre(ServerLevel level, Entry event, long remaining);
        void start(ServerLevel level, Entry event);
        /** Active encounters can register their duration at start and share the same clock. */
        default void active(ServerLevel level, Entry event, long remaining) {}
        default void end(ServerLevel level, Entry event) {}
        default void cancelled(ServerLevel level, Entry event) {}
    }

    public record Entry(ResourceLocation type, UUID id, long deadline, CompoundTag data, boolean active) {}
    private record Wake(long at, Entry entry) {}
    private static final Map<ResourceLocation, Handler> TYPES = new HashMap<>();
    private final Map<UUID, Entry> entries = new HashMap<>();
    private final PriorityQueue<Wake> wakes = new PriorityQueue<>(Comparator.comparingLong(Wake::at));

    public static synchronized void register(ResourceLocation type, Handler handler) {
        if (TYPES.putIfAbsent(type, handler) != null) throw new IllegalArgumentException("Duplicate world event " + type);
    }

    public static Set<ResourceLocation> registeredTypes() { return Set.copyOf(TYPES.keySet()); }

    public static WorldEventQueue get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(WorldEventQueue::new, (tag, registries) -> WorldEventQueue.load(tag), null), "annoyinglib_world_events");
    }

    public Entry find(UUID id) { return entries.get(id); }

    public boolean schedule(ServerLevel level, ResourceLocation type, UUID id, int delay, CompoundTag payload) {
        return enqueue(level, type, id, delay, payload, false);
    }

    public boolean activate(ServerLevel level, ResourceLocation type, UUID id, long duration, CompoundTag payload) {
        return enqueue(level, type, id, duration, payload, true);
    }

    private boolean enqueue(ServerLevel level, ResourceLocation type, UUID id, long delay, CompoundTag payload, boolean active) {
        if (!TYPES.containsKey(type) || delay <= 0) throw new IllegalArgumentException("Invalid countdown " + type);
        Entry entry = new Entry(type, id, level.getGameTime() + delay, payload.copy(), active);
        if (entries.putIfAbsent(id, entry) != null) return false;
        update(level, entry);
        return entries.get(id) == entry;
    }

    public void finishWithin(ServerLevel level, UUID id, int ticks) {
        Entry old = find(id);
        long deadline = level.getGameTime() + Math.max(1, ticks);
        if (old == null || !old.active() || deadline >= old.deadline()) return;
        Entry entry = new Entry(old.type(), old.id(), deadline, old.data(), true);
        entries.put(id, entry);
        update(level, entry);
    }

    public boolean cancel(ServerLevel level, UUID id) {
        Entry entry = entries.remove(id);
        if (entry == null) return false;
        setDirty();
        Handler handler = TYPES.get(entry.type());
        if (handler != null) handler.cancelled(level, entry);
        return true;
    }

    private void update(ServerLevel level, Entry entry) {
        Handler handler = TYPES.get(entry.type());
        long remaining = entry.deadline() - level.getGameTime();
        setDirty();
        if (handler == null) { entries.remove(entry.id()); return; }
        if (remaining <= 0) {
            entries.remove(entry.id());
            if (entry.active()) handler.end(level, entry);
            else handler.start(level, entry);
            return;
        }
        if (entry.active()) handler.active(level, entry, remaining);
        else if (!handler.pre(level, entry, remaining)) {
            if (entries.get(entry.id()) == entry) cancel(level, entry.id());
        }
        if (entries.get(entry.id()) == entry) {
            long step = remaining > 200 ? 100 : 20;
            long boundary = remaining > 200 ? 200 : 0;
            long delay = (remaining - boundary - 1) % step + 1;
            wakes.add(new Wake(level.getGameTime() + delay, entry));
        }
    }

    @SubscribeEvent
    public static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        WorldEventQueue queue = get(level);
        while (!queue.wakes.isEmpty() && queue.wakes.peek().at() <= level.getGameTime()) {
            Entry entry = queue.wakes.remove().entry();
            if (queue.entries.get(entry.id()) == entry) queue.update(level, entry);
        }
    }

    private static WorldEventQueue load(CompoundTag tag) {
        WorldEventQueue queue = new WorldEventQueue();
        for (Tag value : tag.getList("Events", Tag.TAG_COMPOUND)) {
            CompoundTag data = (CompoundTag) value;
            ResourceLocation type = ResourceLocation.tryParse(data.getString("Type"));
            if (type == null || !data.hasUUID("Id")) continue;
            Entry entry = new Entry(type, data.getUUID("Id"), data.getLong("Deadline"), data.getCompound("Data"), data.getBoolean("Active"));
            queue.entries.put(entry.id(), entry);
            queue.wakes.add(new Wake(data.getLong("Next"), entry));
        }
        return queue;
    }

    @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag events = new ListTag();
        for (Wake wake : wakes) {
            Entry entry = wake.entry();
            if (entries.get(entry.id()) != entry) continue;
            CompoundTag data = new CompoundTag();
            data.putString("Type", entry.type().toString());
            data.putUUID("Id", entry.id());
            data.putLong("Deadline", entry.deadline());
            data.putLong("Next", wake.at());
            data.putBoolean("Active", entry.active());
            data.put("Data", entry.data().copy());
            events.add(data);
        }
        tag.put("Events", events);
        return tag;
    }
}
