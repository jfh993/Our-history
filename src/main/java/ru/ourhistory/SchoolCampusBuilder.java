package ru.ourhistory;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Builds an explorable school campus around the command sender.
 * The build is intentionally deterministic and uses vanilla blocks only.
 */
@Mod.EventBusSubscriber(modid = OurHistoryMod.MOD_ID)
public final class SchoolCampusBuilder {
    private static final int WIDTH = 45;
    private static final int DEPTH = 35;
    private static final int HEIGHT = 8;

    private SchoolCampusBuilder() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("ohschool")
            .executes(ctx -> build(ctx.getSource().getPlayerOrException()))
            .then(Commands.literal("help").executes(ctx -> {
                ctx.getSource().sendSuccess(() -> Component.literal(
                    "§e/ohschool §7— построить школьный кампус вокруг себя. §cКоманда заменяет блоки внутри области 45×35."
                ), false);
                return 1;
            })));
    }

    private static int build(ServerPlayer player) {
        Level level = player.level();
        BlockPos origin = player.blockPosition().offset(-WIDTH / 2, -1, -DEPTH / 2);
        if (!level.hasChunksAt(origin.offset(-2, 0, -2), origin.offset(WIDTH + 2, HEIGHT + 3, DEPTH + 2))) {
            player.sendSystemMessage(Component.literal("§cНе все чанки школьной площадки загружены. Подойди к более ровному и открытому месту."));
            return 0;
        }

        buildGround(level, origin);
        buildMainBuilding(level, origin);
        buildClassrooms(level, origin);
        buildLibrary(level, origin);
        buildGym(level, origin);
        buildCourtyard(level, origin);

        BlockPos entrance = origin.offset(WIDTH / 2, 1, 2);
        player.teleportTo(entrance.getX() + 0.5, entrance.getY(), entrance.getZ() + 0.5,
                player.getYRot(), player.getXRot());
        player.sendSystemMessage(Component.literal("§a§lШКОЛЬНЫЙ КАМПУС ПОСТРОЕН"));
        player.sendSystemMessage(Component.literal("§7Исследуй кабинеты, библиотеку, спортзал и двор."));
        player.sendSystemMessage(Component.literal("§eПодсказка: §fиспользуй /ohquest, чтобы продолжить сюжет."));
        return 1;
    }

    private static void put(Level level, BlockPos origin, int x, int y, int z, BlockState state) {
        level.setBlock(origin.offset(x, y, z), state, 3);
    }

    private static void fill(Level level, BlockPos origin, int x1, int y1, int z1,
                             int x2, int y2, int z2, BlockState state) {
        for (int x = x1; x <= x2; x++)
            for (int y = y1; y <= y2; y++)
                for (int z = z1; z <= z2; z++)
                    put(level, origin, x, y, z, state);
    }

    private static void buildGround(Level level, BlockPos o) {
        fill(level, o, -3, 0, -3, WIDTH + 2, 0, DEPTH + 2, Blocks.GRASS_BLOCK.defaultBlockState());
        fill(level, o, 0, 0, 0, WIDTH - 1, 0, DEPTH - 1, Blocks.SMOOTH_STONE.defaultBlockState());
        fill(level, o, 2, 0, 2, WIDTH - 3, 0, DEPTH - 3, Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState());
    }

    private static void buildMainBuilding(Level level, BlockPos o) {
        // Outer shell, roof and a long central corridor.
        fill(level, o, 2, 1, 5, 42, 1, 29, Blocks.POLISHED_ANDESITE.defaultBlockState());
        fill(level, o, 2, HEIGHT, 5, 42, HEIGHT, 29, Blocks.QUARTZ_BLOCK.defaultBlockState());
        fill(level, o, 2, 2, 5, 2, HEIGHT - 1, 29, Blocks.WHITE_CONCRETE.defaultBlockState());
        fill(level, o, 42, 2, 5, 42, HEIGHT - 1, 29, Blocks.WHITE_CONCRETE.defaultBlockState());
        fill(level, o, 2, 2, 5, 42, HEIGHT - 1, 5, Blocks.WHITE_CONCRETE.defaultBlockState());
        fill(level, o, 2, 2, 29, 42, HEIGHT - 1, 29, Blocks.WHITE_CONCRETE.defaultBlockState());

        // Window strips along both long facades.
        for (int x = 5; x <= 39; x += 4) {
            for (int y = 3; y <= 5; y++) {
                put(level, o, x, y, 5, Blocks.GLASS.defaultBlockState());
                put(level, o, x, y, 29, Blocks.GLASS.defaultBlockState());
            }
        }

        // Corridor dividing north and south classroom wings.
        fill(level, o, 3, 2, 16, 41, HEIGHT - 1, 18, Blocks.SMOOTH_STONE.defaultBlockState());
        fill(level, o, 3, 2, 16, 41, 2, 18, Blocks.SMOOTH_STONE.defaultBlockState());
        for (int x = 5; x < 42; x += 6) {
            put(level, o, x, 6, 17, Blocks.SEA_LANTERN.defaultBlockState());
        }

        // Entrance opening and glass entrance canopy.
        fill(level, o, 20, 2, 5, 24, 4, 5, Blocks.AIR.defaultBlockState());
        fill(level, o, 19, 5, 3, 25, 5, 6, Blocks.GLASS.defaultBlockState());
        fill(level, o, 19, 1, 4, 25, 1, 4, Blocks.STONE_BRICK_SLAB.defaultBlockState());
        put(level, o, 19, 2, 6, Blocks.LANTERN.defaultBlockState());
        put(level, o, 25, 2, 6, Blocks.LANTERN.defaultBlockState());

        // Cross walls make four classrooms on either side of the hall.
        for (int z : new int[]{10, 23}) {
            fill(level, o, 4, 2, z, 19, 5, z, Blocks.WHITE_CONCRETE.defaultBlockState());
            fill(level, o, 25, 2, z, 40, 5, z, Blocks.WHITE_CONCRETE.defaultBlockState());
            for (int x : new int[]{11, 33}) {
                fill(level, o, x, 2, z, x, 5, z, Blocks.AIR.defaultBlockState());
            }
        }
        // Open classroom doorways facing the corridor.
        for (int x : new int[]{8, 15, 29, 36}) {
            fill(level, o, x, 2, 15, x + 1, 4, 15, Blocks.AIR.defaultBlockState());
            fill(level, o, x, 2, 19, x + 1, 4, 19, Blocks.AIR.defaultBlockState());
        }
    }

    private static void buildClassrooms(Level level, BlockPos o) {
        for (int[] room : new int[][]{{4,6,9,15},{26,6,31,15},{4,20,9,28},{26,20,31,28},
                {12,6,19,15},{33,6,40,15},{12,20,19,28},{33,20,40,28}}) {
            int x1=room[0], z1=room[1], x2=room[2], z2=room[3];
            fill(level, o, x1+1, 2, z1+1, x2-1, 2, z2-1, Blocks.SPRUCE_PLANKS.defaultBlockState());
            for (int x=x1+1; x<=x2-1; x+=2) {
                put(level, o, x, 2, z1+1, Blocks.OAK_PLANKS.defaultBlockState());
                put(level, o, x, 3, z1+1, Blocks.OAK_STAIRS.defaultBlockState());
                put(level, o, x, 2, z1+3, Blocks.OAK_PLANKS.defaultBlockState());
                put(level, o, x, 3, z1+3, Blocks.OAK_STAIRS.defaultBlockState());
            }
            fill(level, o, x1+1, 3, z2-1, x2-1, 4, z2-1, Blocks.GREEN_CONCRETE.defaultBlockState());
            put(level, o, x1+1, 6, z1+1, Blocks.SEA_LANTERN.defaultBlockState());
        }
    }

    private static void buildLibrary(Level level, BlockPos o) {
        // Library occupies the west end of the ground floor.
        fill(level, o, 3, 2, 6, 10, 5, 14, Blocks.AIR.defaultBlockState());
        fill(level, o, 3, 2, 6, 10, 2, 14, Blocks.SPRUCE_PLANKS.defaultBlockState());
        for (int z=7; z<=13; z+=3) {
            fill(level, o, 4, 2, z, 4, 4, z, Blocks.BOOKSHELF.defaultBlockState());
            fill(level, o, 6, 2, z, 6, 4, z, Blocks.BOOKSHELF.defaultBlockState());
            fill(level, o, 8, 2, z, 8, 4, z, Blocks.BOOKSHELF.defaultBlockState());
        }
        put(level, o, 9, 6, 7, Blocks.LANTERN.defaultBlockState());
        put(level, o, 9, 6, 13, Blocks.LANTERN.defaultBlockState());
    }

    private static void buildGym(Level level, BlockPos o) {
        // Gym annex on the east side of the school.
        fill(level, o, 34, 1, 19, 42, 1, 29, Blocks.SMOOTH_STONE.defaultBlockState());
        fill(level, o, 34, 7, 19, 42, 7, 29, Blocks.SMOOTH_STONE.defaultBlockState());
        fill(level, o, 34, 2, 19, 34, 6, 29, Blocks.WHITE_CONCRETE.defaultBlockState());
        fill(level, o, 42, 2, 19, 42, 6, 29, Blocks.WHITE_CONCRETE.defaultBlockState());
        fill(level, o, 34, 2, 19, 42, 6, 19, Blocks.WHITE_CONCRETE.defaultBlockState());
        fill(level, o, 34, 2, 29, 42, 6, 29, Blocks.WHITE_CONCRETE.defaultBlockState());
        fill(level, o, 35, 2, 20, 41, 2, 28, Blocks.SPRUCE_PLANKS.defaultBlockState());
        for (int x=36; x<=40; x+=4) {
            put(level, o, x, 3, 20, Blocks.RED_CONCRETE.defaultBlockState());
            put(level, o, x, 4, 20, Blocks.RED_CONCRETE.defaultBlockState());
            put(level, o, x, 5, 20, Blocks.RED_CONCRETE.defaultBlockState());
            put(level, o, x, 3, 28, Blocks.BLUE_CONCRETE.defaultBlockState());
            put(level, o, x, 4, 28, Blocks.BLUE_CONCRETE.defaultBlockState());
            put(level, o, x, 5, 28, Blocks.BLUE_CONCRETE.defaultBlockState());
        }
        put(level, o, 38, 6, 24, Blocks.SEA_LANTERN.defaultBlockState());
    }

    private static void buildCourtyard(Level level, BlockPos o) {
        fill(level, o, 14, 0, 1, 30, 0, 3, Blocks.STONE_BRICKS.defaultBlockState());
        fill(level, o, 14, 0, 31, 30, 0, 33, Blocks.STONE_BRICKS.defaultBlockState());
        // Small planted square and benches.
        fill(level, o, 4, 0, 31, 10, 0, 33, Blocks.OAK_LEAVES.defaultBlockState());
        put(level, o, 7, 1, 32, Blocks.OAK_LOG.defaultBlockState());
        put(level, o, 12, 1, 2, Blocks.LANTERN.defaultBlockState());
        put(level, o, 32, 1, 2, Blocks.LANTERN.defaultBlockState());
        for (int x : new int[]{15, 29}) {
            put(level, o, x, 1, 2, Blocks.OAK_PLANKS.defaultBlockState());
            put(level, o, x, 2, 2, Blocks.OAK_STAIRS.defaultBlockState());
        }
        // A little outdoor court with markings.
        fill(level, o, 14, 0, 31, 30, 0, 33, Blocks.SMOOTH_STONE.defaultBlockState());
        fill(level, o, 14, 0, 32, 30, 0, 32, Blocks.WHITE_CONCRETE.defaultBlockState());
    }
}
