package ru.ourhistory;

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

/** Main open-world city hub. The school is one district inside this single playable map. */
@Mod.EventBusSubscriber(modid = OurHistoryMod.MOD_ID)
public final class CityBuilder {
    private static final int SIZE = 129;
    private static final int HEIGHT = 18;
    private CityBuilder() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("ohcity")
            .executes(ctx -> build(ctx.getSource().getPlayerOrException()))
            .then(Commands.literal("help").executes(ctx -> {
                ctx.getSource().sendSuccess(() -> Component.literal(
                    "§e/ohcity §7— создать главный город истории. §cПлощадка 129×129 блоков будет перестроена."
                ), false);
                return 1;
            })));
    }

    private static int build(ServerPlayer player) {
        Level level=player.level();
        BlockPos o=player.blockPosition().offset(-SIZE/2,-1,-SIZE/2);
        if(!level.hasChunksAt(o.offset(-2,0,-2),o.offset(SIZE+2,HEIGHT+3,SIZE+2))) {
            player.sendSystemMessage(Component.literal("§cНе все чанки города загружены. Подойди к открытому месту и повтори /ohcity."));
            return 0;
        }
        ground(level,o);
        roads(level,o);
        school(level,o);
        apartments(level,o,12,12,34,36,Blocks.BRICKS.defaultBlockState(),4);
        apartments(level,o,92,12,116,36,Blocks.SPRUCE_PLANKS.defaultBlockState(),5);
        cafe(level,o);
        shops(level,o);
        park(level,o);
        houses(level,o);
        plaza(level,o);
        markers(level,o);
        player.getPersistentData().putInt("ourhistory_city_x",o.getX());
        player.getPersistentData().putInt("ourhistory_city_y",o.getY());
        player.getPersistentData().putInt("ourhistory_city_z",o.getZ());
        BlockPos spawn=o.offset(64,1,58);
        player.teleportTo(spawn.getX()+0.5,(double)spawn.getY(),spawn.getZ()+0.5);
        StoryQuestSystem.onCityBuilt(player);
        player.sendSystemMessage(Component.literal("§a§lГОРОД ПОСТРОЕН"));
        player.sendSystemMessage(Component.literal("§7Это главный мир истории: школа, жилые кварталы, кафе, магазины, парк и площадь."));
        player.sendSystemMessage(Component.literal("§eИсследуй город и используй §f/ohquest §eдля текущей цели."));
        return 1;
    }

    private static void p(Level l,BlockPos o,int x,int y,int z,BlockState s){l.setBlock(o.offset(x,y,z),s,3);}
    private static void f(Level l,BlockPos o,int x1,int y1,int z1,int x2,int y2,int z2,BlockState s){
        for(int x=x1;x<=x2;x++)for(int y=y1;y<=y2;y++)for(int z=z1;z<=z2;z++)p(l,o,x,y,z,s);
    }
    private static void ground(Level l,BlockPos o){
        f(l,o,-2,0,-2,SIZE+1,0,SIZE+1,Blocks.GRASS_BLOCK.defaultBlockState());
        f(l,o,0,0,0,SIZE-1,0,SIZE-1,Blocks.GRASS_BLOCK.defaultBlockState());
    }
    private static void roads(Level l,BlockPos o){
        f(l,o,0,0,60,SIZE-1,0,68,Blocks.GRAY_CONCRETE.defaultBlockState());
        f(l,o,60,0,0,68,0,SIZE-1,Blocks.GRAY_CONCRETE.defaultBlockState());
        f(l,o,0,0,56,SIZE-1,0,59,Blocks.STONE_BRICKS.defaultBlockState());
        f(l,o,0,0,69,SIZE-1,0,72,Blocks.STONE_BRICKS.defaultBlockState());
        f(l,o,56,0,0,59,0,SIZE-1,Blocks.STONE_BRICKS.defaultBlockState());
        f(l,o,69,0,0,72,0,SIZE-1,Blocks.STONE_BRICKS.defaultBlockState());
        for(int x=4;x<125;x+=8) p(l,o,x,1,64,Blocks.WHITE_CONCRETE.defaultBlockState());
        for(int z=4;z<125;z+=8) p(l,o,64,1,z,Blocks.WHITE_CONCRETE.defaultBlockState());
        for(int x:new int[]{8,48,80,120})for(int z:new int[]{8,48,80,120})lamp(l,o,x,z);
    }
    private static void lamp(Level l,BlockPos o,int x,int z){
        f(l,o,x,1,z,x,4,z,Blocks.IRON_BARS.defaultBlockState());
        p(l,o,x,5,z,Blocks.LANTERN.defaultBlockState());
    }
    private static void building(Level l,BlockPos o,int x1,int z1,int x2,int z2,BlockState wall,int floors){
        int top=2+floors*4;
        f(l,o,x1,1,z1,x2,1,z2,Blocks.POLISHED_ANDESITE.defaultBlockState());
        f(l,o,x1,top,z1,x2,top,z2,Blocks.DEEPSLATE_TILES.defaultBlockState());
        f(l,o,x1,2,z1,x1,top-1,z2,wall); f(l,o,x2,2,z1,x2,top-1,z2,wall);
        f(l,o,x1,2,z1,x2,top-1,z1,wall); f(l,o,x1,2,z2,x2,top-1,z2,wall);
        f(l,o,x1+1,2,z1+1,x2-1,2,z2-1,Blocks.SPRUCE_PLANKS.defaultBlockState());
        for(int floor=0;floor<floors;floor++){
            int y=3+floor*4;
            for(int x=x1+2;x<x2-1;x+=4){
                for(int yy=y;yy<y+2;yy++){
                    p(l,o,x,yy,z1,Blocks.GLASS.defaultBlockState());
                    p(l,o,x,yy,z2,Blocks.GLASS.defaultBlockState());
                }
            }
            for(int z=z1+2;z<z2-1;z+=4){
                for(int yy=y;yy<y+2;yy++){
                    p(l,o,x1,yy,z,Blocks.GLASS.defaultBlockState());
                    p(l,o,x2,yy,z,Blocks.GLASS.defaultBlockState());
                }
            }
            if(floor>0) f(l,o,x1+1,2+floor*4,z1+1,x2-1,2+floor*4,z2-1,Blocks.OAK_PLANKS.defaultBlockState());
        }
        f(l,o,(x1+x2)/2,2,z1,(x1+x2)/2,3,z1,Blocks.AIR.defaultBlockState());
        p(l,o,(x1+x2)/2-1,2,z1-1,Blocks.LANTERN.defaultBlockState());
        p(l,o,(x1+x2)/2+1,2,z1-1,Blocks.LANTERN.defaultBlockState());
    }
    private static void apartments(Level l,BlockPos o,int x1,int z1,int x2,int z2,BlockState wall,int floors){
        building(l,o,x1,z1,x2,z2,wall,floors);
        for(int x=x1+3;x<x2-2;x+=5)for(int z=z1+3;z<z2-2;z+=5){
            p(l,o,x,2,z,Blocks.OAK_PLANKS.defaultBlockState());
            p(l,o,x+1,2,z,Blocks.OAK_STAIRS.defaultBlockState());
        }
    }
    private static void school(Level l,BlockPos o){
        building(l,o,12,82,49,116,Blocks.WHITE_CONCRETE.defaultBlockState(),2);
        f(l,o,13,2,83,48,2,115,Blocks.SMOOTH_STONE.defaultBlockState());
        for(int x=17;x<45;x+=6){
            f(l,o,x,2,88,x+2,2,91,Blocks.OAK_PLANKS.defaultBlockState());
            p(l,o,x,3,88,Blocks.OAK_STAIRS.defaultBlockState());
        }
        f(l,o,26,2,82,35,4,82,Blocks.AIR.defaultBlockState());
        p(l,o,30,3,84,Blocks.BELL.defaultBlockState());
        p(l,o,30,9,99,Blocks.SEA_LANTERN.defaultBlockState());
    }
    private static void cafe(Level l,BlockPos o){
        building(l,o,82,12,116,35,Blocks.ORANGE_TERRACOTTA.defaultBlockState(),1);
        f(l,o,84,2,14,114,2,33,Blocks.SPRUCE_PLANKS.defaultBlockState());
        f(l,o,92,2,20,106,2,21,Blocks.OAK_PLANKS.defaultBlockState());
        for(int x:new int[]{88,98,108})for(int z:new int[]{25,30}){
            p(l,o,x,2,z,Blocks.OAK_FENCE.defaultBlockState());
            p(l,o,x,3,z,Blocks.OAK_PRESSURE_PLATE.defaultBlockState());
        }
        p(l,o,99,2,14,Blocks.BELL.defaultBlockState());
        p(l,o,99,5,13,Blocks.LANTERN.defaultBlockState());
    }
    private static void shops(Level l,BlockPos o){
        building(l,o,82,82,116,113,Blocks.LIGHT_BLUE_TERRACOTTA.defaultBlockState(),2);
        f(l,o,83,2,83,115,2,112,Blocks.SMOOTH_STONE.defaultBlockState());
        for(int x=87;x<114;x+=8){
            f(l,o,x,2,82,x+4,4,82,Blocks.GLASS.defaultBlockState());
            f(l,o,x,2,84,x+4,2,90,Blocks.BARREL.defaultBlockState());
        }
        p(l,o,99,3,91,Blocks.LECTERN.defaultBlockState());
    }
    private static void park(Level l,BlockPos o){
        f(l,o,12,0,12,48,0,48,Blocks.MOSS_BLOCK.defaultBlockState());
        f(l,o,15,0,15,45,0,45,Blocks.GRASS_BLOCK.defaultBlockState());
        f(l,o,27,0,27,33,0,33,Blocks.WATER.defaultBlockState());
        f(l,o,28,1,28,32,1,32,Blocks.WATER.defaultBlockState());
        for(int[] tree:new int[][]{{18,19},{39,19},{18,40},{40,40},{24,44},{35,16}}){
            f(l,o,tree[0],1,tree[1],tree[0],4,tree[1],Blocks.OAK_LOG.defaultBlockState());
            f(l,o,tree[0]-2,4,tree[1]-2,tree[0]+2,6,tree[1]+2,Blocks.OAK_LEAVES.defaultBlockState());
        }
        for(int[] bench:new int[][]{{21,30},{39,30},{30,21},{30,39}}){
            f(l,o,bench[0]-1,1,bench[1],bench[0]+1,1,bench[1],Blocks.SPRUCE_SLAB.defaultBlockState());
            p(l,o,bench[0]-1,2,bench[1],Blocks.SPRUCE_STAIRS.defaultBlockState());
            p(l,o,bench[0]+1,2,bench[1],Blocks.SPRUCE_STAIRS.defaultBlockState());
        }
        for(int x=15;x<=45;x+=10)lamp(l,o,x,14);
    }
    private static void houses(Level l,BlockPos o){
        building(l,o,12,12,34,35,Blocks.WHITE_TERRACOTTA.defaultBlockState(),2);
        building(l,o,92,12,116,35,Blocks.YELLOW_TERRACOTTA.defaultBlockState(),2);
        for(int x:new int[]{17,27,97,108}){
            p(l,o,x,1,38,Blocks.OAK_LOG.defaultBlockState());
            f(l,o,x-2,2,37,x+2,4,41,Blocks.OAK_LEAVES.defaultBlockState());
        }
    }
    private static void plaza(Level l,BlockPos o){
        f(l,o,76,0,76,84,0,84,Blocks.SMOOTH_STONE.defaultBlockState());
        f(l,o,78,0,78,82,0,82,Blocks.QUARTZ_BLOCK.defaultBlockState());
        f(l,o,79,1,79,81,1,81,Blocks.WATER.defaultBlockState());
        p(l,o,80,2,80,Blocks.SEA_LANTERN.defaultBlockState());
        for(int[] pos:new int[][]{{76,76},{84,76},{76,84},{84,84}})lamp(l,o,pos[0],pos[1]);
    }
    private static void markers(Level l,BlockPos o){
        p(l,o,30,2,30,Blocks.BELL.defaultBlockState());       // park fountain
        p(l,o,99,2,14,Blocks.BELL.defaultBlockState());       // cafe counter
        p(l,o,99,3,91,Blocks.LECTERN.defaultBlockState());    // shopping arcade
        p(l,o,30,3,84,Blocks.CHISELED_BOOKSHELF.defaultBlockState()); // school
    }
}
