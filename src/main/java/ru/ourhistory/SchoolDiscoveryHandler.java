package ru.ourhistory;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Turns four school set pieces into one-time story exploration discoveries. */
@Mod.EventBusSubscriber(modid = OurHistoryMod.MOD_ID)
public final class SchoolDiscoveryHandler {
    private SchoolDiscoveryHandler() {}

    @SubscribeEvent
    public static void onMarkerUse(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.level().isClientSide) return;

        var data = player.getPersistentData();
        if (!data.contains("ourhistory_campus_x")) return;
        BlockPos origin = new BlockPos(
            data.getInt("ourhistory_campus_x"),
            data.getInt("ourhistory_campus_y"),
            data.getInt("ourhistory_campus_z")
        );
        BlockPos clicked = event.getPos();
        if (clicked.equals(origin.offset(5, 3, 8))) {
            discover(player, event, 1, "Архив библиотеки",
                "На полках старые учебники и тетради. Кажется, здесь можно найти подсказки о школьных днях.");
        } else if (clicked.equals(origin.offset(16, 3, 8))) {
            discover(player, event, 2, "Учебный кабинет",
                "Обычный класс: парты, доска и воспоминания о том, как всё началось.");
        } else if (clicked.equals(origin.offset(38, 3, 24))) {
            discover(player, event, 4, "Спортивный зал",
                "Здесь можно устроить небольшое испытание на меткость. Пока это только точка исследования.");
        } else if (clicked.equals(origin.offset(22, 1, 2))) {
            discover(player, event, 8, "Школьный двор",
                "Школьный двор соединяет все корпуса. Осмотрись: ты нашёл все четыре места?");
        }
    }

    private static void discover(ServerPlayer player, PlayerInteractEvent.RightClickBlock event,
                                 int bit, String name, String description) {
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        StoryQuestSystem.onSchoolDiscovery(player, bit, name);
        player.sendSystemMessage(Component.literal("§7" + description));
    }
}
