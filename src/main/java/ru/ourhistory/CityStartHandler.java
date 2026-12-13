package ru.ourhistory;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** New players enter the story in the central square on their first world join. */
@Mod.EventBusSubscriber(modid = OurHistoryMod.MOD_ID)
public final class CityStartHandler {
    private CityStartHandler() {}

    @SubscribeEvent
    public static void onFirstJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.level().dimension() != Level.OVERWORLD) return;
        if (player.getPersistentData().getBoolean("ourhistory_city_intro_done")) return;

        BlockPos start = new BlockPos(0, 81, 0);
        player.serverLevel().setDefaultSpawnPos(start, 0.0F);
        player.getPersistentData().putBoolean("ourhistory_city_intro_done", true);
        player.teleportTo(0.5D, 81.0D, 12.5D);
        player.sendSystemMessage(Component.literal("§6§lНАША ИСТОРИЯ"));
        player.sendSystemMessage(Component.literal("§eДобро пожаловать в город. Это главный мир вашего приключения."));
        player.sendSystemMessage(Component.literal("§7Исследуй районы, найди знакомые места и открой журнал заданий: §f/ohquest"));
        StoryQuestSystem.onCityBuilt(player);
    }
}
