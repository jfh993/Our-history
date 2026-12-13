package ru.ourhistory;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.saveddata.SavedData;

/** Persists which procedural city chunks have already been generated. */
public final class CityChunkData extends SavedData {
    private final Set<Long> generated = new HashSet<>();

    public CityChunkData() {}

    public static CityChunkData load(CompoundTag tag) {
        CityChunkData data = new CityChunkData();
        long[] values = tag.getLongArray("generated_chunks");
        for (long value : values) data.generated.add(value);
        return data;
    }

    public boolean isGenerated(long chunkKey) {
        return generated.contains(chunkKey);
    }

    public void markGenerated(long chunkKey) {
        if (generated.add(chunkKey)) setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        long[] values = new long[generated.size()];
        int index = 0;
        for (long value : generated) values[index++] = value;
        tag.put("generated_chunks", new LongArrayTag(values));
        return tag;
    }
}
