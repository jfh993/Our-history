package ru.ourhistory;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Four landmark interactions make the city itself the first exploration chapter. */
@Mod.EventBusSubscriber(modid = OurHistoryMod.MOD_ID)
public final class CityDiscoveryHandler {
    private CityDiscoveryHandler() {}

    @SubscribeEvent
    public static void onLandmarkUse(PlayerInteractEvent.RightClickBlock event) {
        if(event.getHand()!=InteractionHand.MAIN_HAND) return;
        if(!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide) return;
        var data=player.getPersistentData();
        if(!data.contains("ourhistory_city_x")) return;
        BlockPos o=new BlockPos(data.getInt("ourhistory_city_x"),data.getInt("ourhistory_city_y"),data.getInt("ourhistory_city_z"));
        BlockPos b=event.getPos();
        if(b.equals(o.offset(30,2,100))) discover(player,event,1,"Городской парк",
            "Тихий парк с фонтаном и скамейками. Здесь можно отдохнуть от городского шума.");
        else if(b.equals(o.offset(99,2,42))) discover(player,event,2,"Кафе на главной улице",
            "Небольшое кафе — место, где горожане встречаются и разговаривают.");
        else if(b.equals(o.offset(99,3,91))) discover(player,event,4,"Торговый центр",
            "В торговой галерее расположены магазины и игровые уголки.");
        else if(b.equals(o.offset(30,3,14))) discover(player,event,8,"Школьный район",
            "Школа — важная часть города, но вся история теперь разворачивается в большом открытом мире.");
    }
    private static void discover(ServerPlayer p,PlayerInteractEvent.RightClickBlock e,int bit,String name,String text){
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        StoryQuestSystem.onCityDiscovery(p,bit,name);
        p.sendSystemMessage(Component.literal("§7"+text));
    }
}
