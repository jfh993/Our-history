package ru.ourhistory;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class SchoolBlueprintItem extends Item {
    public SchoolBlueprintItem(Properties properties) { super(properties); }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide) return InteractionResult.SUCCESS;
        BlockPos origin = context.getClickedPos().relative(context.getClickedFace()).above();
        int width = 17, depth = 13, height = 6;
        // A compact two-classroom school wing with a central corridor.
        for (int x = 0; x < width; x++) for (int z = 0; z < depth; z++) {
            BlockPos floor = origin.offset(x, 0, z);
            level.setBlock(floor, Blocks.SMOOTH_STONE.defaultBlockState(), 3);
            level.setBlock(origin.offset(x, height, z), Blocks.SMOOTH_STONE.defaultBlockState(), 3);
            for (int y = 1; y < height; y++) {
                boolean edge = x == 0 || x == width - 1 || z == 0 || z == depth - 1;
                if (edge) {
                    boolean window = y >= 2 && y <= 3 && (x == 0 || x == width - 1) && z % 4 != 0;
                    level.setBlock(origin.offset(x, y, z), window ? Blocks.GLASS.defaultBlockState() : Blocks.WHITE_CONCRETE.defaultBlockState(), 3);
                }
            }
        }
        // Interior partition leaves the front half as a corridor.
        for (int z = 0; z < 7; z++) {
            level.setBlock(origin.offset(8, 1, z), Blocks.WHITE_CONCRETE.defaultBlockState(), 3);
            level.setBlock(origin.offset(8, 2, z), Blocks.WHITE_CONCRETE.defaultBlockState(), 3);
            level.setBlock(origin.offset(8, 3, z), Blocks.WHITE_CONCRETE.defaultBlockState(), 3);
        }
        // Classroom chalkboards and paired desk rows.
        for (int baseX : new int[]{2, 10}) {
            for (int x = baseX; x < baseX + 5; x++) level.setBlock(origin.offset(x, 2, 11), Blocks.GREEN_CONCRETE.defaultBlockState(), 3);
            for (int z : new int[]{3, 5, 7, 9}) for (int x : new int[]{baseX + 1, baseX + 3}) {
                level.setBlock(origin.offset(x, 1, z), Blocks.OAK_PLANKS.defaultBlockState(), 3);
                level.setBlock(origin.offset(x, 2, z), Blocks.OAK_STAIRS.defaultBlockState(), 3);
            }
        }
        // Entrance opening and a simple school sign.
        for (int y = 1; y <= 2; y++) level.setBlock(origin.offset(8, y, 0), Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(origin.offset(8, 1, 1), Blocks.RED_CARPET.defaultBlockState(), 3);
        context.getPlayer().displayClientMessage(net.minecraft.network.chat.Component.literal("§aШкольное крыло построено: две классные комнаты, коридор, окна и парты."), true);
        return InteractionResult.CONSUME;
    }
}
