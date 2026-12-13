package ru.ourhistory;

import java.util.BitSet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;

/** Compact persistent bitset: one bit per possible chunk in the 38 km city footprint. */
public final class CityChunkData extends SavedData {
    private static final int CHUNK_RADIUS = 1_188;
    private static final int DIAMETER = CHUNK_RADIUS * 2;
    private final BitSet generated = new BitSet(DIAMETER * DIAMETER);

    public CityChunkData() {}

    public static CityChunkData load(CompoundTag tag) {
        CityChunkData data = new CityChunkData();
        data.generated.or(BitSet.valueOf(tag.getLongArray("generated_chunks")));
        return data;
    }

    private int index(int chunkX, int chunkZ) {
        int x = chunkX + CHUNK_RADIUS;
        int z = chunkZ + CHUNK_RADIUS;
        if (x < 0 || x >= DIAMETER || z < 0 || z >= DIAMETER) return -1;
        return x * DIAMETER + z;
    }

    public boolean isGenerated(int chunkX, int chunkZ) {
        int index = index(chunkX, chunkZ);
        return index >= 0 && generated.get(index);
    }

    public void markGenerated(int chunkX, int chunkZ) {
        int index = index(chunkX, chunkZ);
        if (index >= 0 && !generated.get(index)) {
            generated.set(index);
            setDirty();
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putLongArray("generated_chunks", generated.toLongArray());
        return tag;
    }
}
