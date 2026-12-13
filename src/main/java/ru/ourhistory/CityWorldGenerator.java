package ru.ourhistory;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Generates a vast, persistent city as chunks are first explored.
 * The urban footprint is approximately 38 x 38 km (about 1,440 km²).
 */
@Mod.EventBusSubscriber(modid = OurHistoryMod.MOD_ID)
public final class CityWorldGenerator {
    public static final int CITY_HALF_SIZE = 19_000;
    private static final int STREET_LEVEL = 80;
    private CityWorldGenerator() {}

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (level.dimension() != Level.OVERWORLD) return;
        ChunkAccess chunk = event.getChunk();
        int chunkX = chunk.getPos().x;
        int chunkZ = chunk.getPos().z;
        int minX = chunkX << 4;
        int minZ = chunkZ << 4;
        if (Math.abs(minX) > CITY_HALF_SIZE || Math.abs(minZ) > CITY_HALF_SIZE) return;

        ServerLevel overworld = level.getServer().overworld();
        CityChunkData data = overworld.getDataStorage().computeIfAbsent(
            CityChunkData::load, CityChunkData::new, "ourhistory_city_chunks");
        long key = chunk.getPos().toLong();
        if (data.isGenerated(key)) return;

        generateChunk(level, minX, minZ);
        data.markGenerated(key);
    }

    private static void generateChunk(ServerLevel level, int minX, int minZ) {
        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int x = minX + dx;
                int z = minZ + dz;
                if (Math.abs(x) > CITY_HALF_SIZE || Math.abs(z) > CITY_HALF_SIZE) continue;

                // Establish a level city platform and clear tree/mountain interference.
                for (int y = 66; y < STREET_LEVEL; y++) {
                    BlockState fill = y < STREET_LEVEL - 2 ? Blocks.STONE.defaultBlockState()
                        : y == STREET_LEVEL - 2 ? Blocks.DIRT.defaultBlockState()
                        : Blocks.GRASS_BLOCK.defaultBlockState();
                    level.setBlock(new BlockPos(x, y, z), fill, 2);
                }
                for (int y = STREET_LEVEL + 1; y <= STREET_LEVEL + 56; y++) {
                    level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 2);
                }

                boolean arterial = Math.floorMod(x, 256) < 16 || Math.floorMod(z, 256) < 16;
                boolean street = Math.floorMod(x, 64) < 7 || Math.floorMod(z, 64) < 7;
                boolean canal = isCanal(x, z);
                if (canal && !arterial) {
                    level.setBlock(new BlockPos(x, STREET_LEVEL, z), Blocks.WATER.defaultBlockState(), 2);
                    if (Math.floorMod(x, 64) < 7 || Math.floorMod(z, 64) < 7) {
                        level.setBlock(new BlockPos(x, STREET_LEVEL, z), Blocks.STONE_BRICKS.defaultBlockState(), 2);
                    }
                    continue;
                }
                if (arterial) {
                    level.setBlock(new BlockPos(x, STREET_LEVEL, z), Blocks.GRAY_CONCRETE.defaultBlockState(), 2);
                    if (Math.floorMod(x + z, 32) < 2) {
                        level.setBlock(new BlockPos(x, STREET_LEVEL + 1, z), Blocks.WHITE_CONCRETE.defaultBlockState(), 2);
                    }
                    continue;
                }
                if (street) {
                    level.setBlock(new BlockPos(x, STREET_LEVEL, z), Blocks.STONE_BRICKS.defaultBlockState(), 2);
                    continue;
                }

                generateLotColumn(level, x, z);
                generateSchoolDistrict(level, x, z);
                generateCentralLandmarks(level, x, z);
                generateFixedLandmarks(level, x, z);
            }
        }
    }

    private static boolean isCanal(int x, int z) {
        if (Math.abs(z) < 5_000) {
            int canalX = (int)(Math.sin(z / 1_100.0) * 280.0);
            if (Math.abs(x - canalX) <= 3) return true;
        }
        if (Math.abs(x) < 5_000) {
            int canalZ = (int)(Math.sin(x / 1_300.0) * 240.0 + 1_200.0);
            if (Math.abs(z - canalZ) <= 3) return true;
        }
        return false;
    }

    private static void generateLotColumn(ServerLevel level, int x, int z) {
        int cellX = Math.floorDiv(x, 64);
        int cellZ = Math.floorDiv(z, 64);
        int localX = Math.floorMod(x, 64);
        int localZ = Math.floorMod(z, 64);
        long hash = mix(((long)cellX << 32) ^ (cellZ & 0xffffffffL));
        boolean park = Math.floorMod(hash, 13) == 0;
        if (park) {
            if ((localX == 16 || localX == 48) && (localZ == 16 || localZ == 48)) {
                column(level, x, STREET_LEVEL + 1, z, Blocks.OAK_LOG.defaultBlockState(), 4);
                for (int yy = STREET_LEVEL + 4; yy <= STREET_LEVEL + 6; yy++) {
                    for (int xx = x - 2; xx <= x + 2; xx++)
                        for (int zz = z - 2; zz <= z + 2; zz++)
                            level.setBlock(new BlockPos(xx, yy, zz), Blocks.OAK_LEAVES.defaultBlockState(), 2);
                }
            }
            if (localX == 30 && localZ >= 18 && localZ <= 45) {
                level.setBlock(new BlockPos(x, STREET_LEVEL + 1, z), Blocks.OAK_PLANKS.defaultBlockState(), 2);
            }
            if (localX == 31 && localZ >= 18 && localZ <= 45) {
                level.setBlock(new BlockPos(x, STREET_LEVEL + 1, z), Blocks.OAK_SLAB.defaultBlockState(), 2);
            }
            return;
        }

        if (localX < 8 || localX > 55 || localZ < 8 || localZ > 55) return;
        int floors = 2 + Math.floorMod(hash >>> 8, 8);
        if (Math.abs(x) < 1_800 && Math.abs(z) < 1_800) floors += 3;
        int top = STREET_LEVEL + floors * 4 + 1;
        boolean perimeter = localX == 8 || localX == 55 || localZ == 8 || localZ == 55;
        boolean window = (localX == 8 || localX == 55) && (localZ % 8 == 0)
            || (localZ == 8 || localZ == 55) && (localX % 8 == 0);
        if (perimeter) {
            BlockState wall = window ? Blocks.GLASS.defaultBlockState()
                : (hash % 3 == 0 ? Blocks.BRICKS.defaultBlockState() : Blocks.WHITE_CONCRETE.defaultBlockState());
            for (int y = STREET_LEVEL + 1; y < top; y++) {
                int floorY = (y - STREET_LEVEL - 1) % 4;
                if (floorY == 0 || floorY == 3 || !window || floorY == 0) {
                    level.setBlock(new BlockPos(x, y, z), wall, 2);
                }
            }
        } else {
            for (int floor = 0; floor < floors; floor++) {
                int y = STREET_LEVEL + 1 + floor * 4;
                level.setBlock(new BlockPos(x, y, z), Blocks.SPRUCE_PLANKS.defaultBlockState(), 2);
            }
        }
        if (localX >= 8 && localX <= 55 && localZ >= 8 && localZ <= 55) {
            level.setBlock(new BlockPos(x, top, z), Blocks.DEEPSLATE_TILES.defaultBlockState(), 2);
        }
        if (localX == 31 && localZ == 8) {
            level.setBlock(new BlockPos(x, STREET_LEVEL + 1, z), Blocks.AIR.defaultBlockState(), 2);
            level.setBlock(new BlockPos(x, STREET_LEVEL + 2, z), Blocks.AIR.defaultBlockState(), 2);
        }
    }

    private static void generateSchoolDistrict(ServerLevel level, int x, int z) {
        // School quarter west of the historic centre, with a broad courtyard.
        if (x < -560 || x > -240 || z < 240 || z > 560) return;
        if (x >= -520 && x <= -280 && z >= 280 && z <= 520) {
            boolean wall = x == -520 || x == -280 || z == 280 || z == 520;
            if (wall) {
                for (int y = STREET_LEVEL + 1; y <= STREET_LEVEL + 13; y++) {
                    level.setBlock(new BlockPos(x, y, z), Blocks.WHITE_CONCRETE.defaultBlockState(), 2);
                }
                if (Math.floorMod(x + z, 16) < 3) {
                    level.setBlock(new BlockPos(x, STREET_LEVEL + 5, z), Blocks.GLASS.defaultBlockState(), 2);
                    level.setBlock(new BlockPos(x, STREET_LEVEL + 6, z), Blocks.GLASS.defaultBlockState(), 2);
                }
            } else if (Math.abs(x + 400) < 4 || Math.abs(z - 400) < 4) {
                level.setBlock(new BlockPos(x, STREET_LEVEL, z), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
            }
        }
        if (x == -400 && z == 400) {
            level.setBlock(new BlockPos(x, STREET_LEVEL + 1, z), Blocks.BELL.defaultBlockState(), 2);
        }
    }

    private static void generateCentralLandmarks(ServerLevel level, int x, int z) {
        if (Math.abs(x) <= 40 && Math.abs(z) <= 40) {
            if (Math.abs(x) <= 8 || Math.abs(z) <= 8) {
                level.setBlock(new BlockPos(x, STREET_LEVEL, z), Blocks.QUARTZ_BLOCK.defaultBlockState(), 2);
            }
            if (Math.abs(x) <= 2 && Math.abs(z) <= 2) {
                level.setBlock(new BlockPos(x, STREET_LEVEL + 1, z), Blocks.WATER.defaultBlockState(), 2);
                level.setBlock(new BlockPos(x, STREET_LEVEL + 2, z), Blocks.WATER.defaultBlockState(), 2);
            }
        }
        if (Math.abs(x - 180) <= 3 && Math.abs(z) < 900) {
            level.setBlock(new BlockPos(x, STREET_LEVEL, z), Blocks.STONE_BRICKS.defaultBlockState(), 2);
            if (Math.floorMod(z, 96) < 12) {
                level.setBlock(new BlockPos(x, STREET_LEVEL + 1, z), Blocks.STONE_BRICK_SLAB.defaultBlockState(), 2);
            }
        }
    }

    private static void generateFixedLandmarks(ServerLevel level, int x, int z) {
        BlockPos pos = new BlockPos(x, STREET_LEVEL + 1, z);

        // A distinct low-rise cafe around the east canal.
        if (x >= 128 && x <= 192 && z >= 128 && z <= 192) {
            boolean edge = x == 128 || x == 192 || z == 128 || z == 192;
            if (edge) {
                for (int y = STREET_LEVEL + 1; y <= STREET_LEVEL + 6; y++)
                    level.setBlock(new BlockPos(x, y, z), y >= STREET_LEVEL + 5 ? Blocks.GLASS.defaultBlockState() : Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 2);
            }
            if (x > 128 && x < 192 && z > 128 && z < 192 && (x % 8 == 0) && (z % 8 == 0))
                level.setBlock(pos, Blocks.SPRUCE_PLANKS.defaultBlockState(), 2);
        }

        // A larger shopping arcade on the opposite side of the centre.
        if (x >= -192 && x <= -128 && z >= 128 && z <= 192) {
            boolean edge = x == -192 || x == -128 || z == 128 || z == 192;
            if (edge) {
                for (int y = STREET_LEVEL + 1; y <= STREET_LEVEL + 10; y++)
                    level.setBlock(new BlockPos(x, y, z), y >= STREET_LEVEL + 7 ? Blocks.GLASS.defaultBlockState() : Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState(), 2);
            }
            if (x > -192 && x < -128 && z > 128 && z < 192 && Math.floorMod(x + z, 12) == 0)
                level.setBlock(pos, Blocks.BARREL.defaultBlockState(), 2);
        }

        // Main school building inside its walled district.
        if (x >= -480 && x <= -320 && z >= 320 && z <= 420) {
            boolean edge = x == -480 || x == -320 || z == 320 || z == 420;
            if (edge) {
                for (int y = STREET_LEVEL + 1; y <= STREET_LEVEL + 13; y++) {
                    boolean window = y % 4 == 2 || y % 4 == 3;
                    level.setBlock(new BlockPos(x, y, z), window ? Blocks.GLASS.defaultBlockState() : Blocks.WHITE_CONCRETE.defaultBlockState(), 2);
                }
            }
            if (!edge && Math.floorMod(x + z, 24) == 0)
                level.setBlock(pos, Blocks.OAK_PLANKS.defaultBlockState(), 2);
        }
        // Place interaction markers last so district decoration never overwrites them.
        if (x == 0 && z == 0) level.setBlock(pos, Blocks.BELL.defaultBlockState(), 2);
        else if (x == 160 && z == 160) level.setBlock(pos, Blocks.BELL.defaultBlockState(), 2);
        else if (x == -160 && z == 160) level.setBlock(pos, Blocks.LECTERN.defaultBlockState(), 2);
        else if (x == -400 && z == 400) level.setBlock(pos, Blocks.CHISELED_BOOKSHELF.defaultBlockState(), 2);
    }

    private static void column(ServerLevel level, int x, int y, int z, BlockState state, int height) {
        for (int i = 0; i < height; i++) level.setBlock(new BlockPos(x, y + i, z), state, 2);
    }

    private static long mix(long value) {
        value = (value ^ (value >>> 30)) * 0xbf58476d1ce4e5b9L;
        value = (value ^ (value >>> 27)) * 0x94d049bb133111ebL;
        return value ^ (value >>> 31);
    }
}
