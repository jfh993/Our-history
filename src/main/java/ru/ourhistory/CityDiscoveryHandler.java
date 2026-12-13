package ru.ourhistory;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Story landmarks in the permanent central districts of the procedural city. */
@Mod.EventBusSubscriber(modid = OurHistoryMod.MOD_ID)
public final class CityDiscoveryHandler {
    private CityDiscoveryHandler() {}

    @SubscribeEvent
    public static void onLandmarkUse(PlayerInteractEvent.RightClickBlock event) {
        if(event.getHand()!=InteractionHand.MAIN_HAND) return;
        if(!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide) return;
        BlockPos b=event.getPos();
        if(b.equals(new BlockPos(0,81,0))) discover(player,event,1,"Центральная площадь",
            "Главная площадь города. Отсюда расходятся большие проспекты и начинаются прогулочные маршруты.");
        else if(b.equals(new BlockPos(160,81,160))) discover(player,event,2,"Кафе на набережной",
            "Небольшое городское кафе рядом с каналом — одно из мест для встреч и разговоров.");
        else if(b.equals(new BlockPos(-160,81,160))) discover(player,event,4,"Торговый пассаж",
            "Большая торговая галерея с магазинами и местами для отдыха.");
        else if(b.equals(new BlockPos(-400,81,400))) discover(player,event,8,"Школьный квартал",
            "Школа находится в отдельном районе огромного города. Это важная часть вашей истории.");
    }
    private static void discover(ServerPlayer p,PlayerInteractEvent.RightClickBlock e,int bit,String name,String text){
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        StoryQuestSystem.onCityDiscovery(p,bit,name);
        p.sendSystemMessage(Component.literal("§7"+text));
    }
}
