package ru.ourhistory;

import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Main campaign milestones. The generated city is the central world hub. */
@Mod.EventBusSubscriber(modid = OurHistoryMod.MOD_ID)
public final class StoryQuestSystem {
    private static final String KEY="ourhistory_quest_stage";
    private static final int ALL_CITY_LANDMARKS=15;
    private static final String[] OBJECTIVES={
        "Исследуй главный город и отправляйся к четырём важным городским местам.",
        "Исследуй четыре места города: парк, кафе, торговый центр и школьный район.",
        "Поговори с Матвеем о самом первом знакомстве.",
        "Найди Эвелину и поговори с ней.",
        "Открой смартфон: в истории появляются Telegram и MAX.",
        "Снова поговори с Эвелиной — после пересадки вы стали общаться чаще.",
        "Обними Эвелину, чтобы отметить момент доверия.",
        "Открой дневник и переживи главу о признании 12 декабря.",
        "Кампания завершена. История останавливается на признании."
    };
    private StoryQuestSystem(){}

    private static int stage(ServerPlayer p){return Math.max(0,Math.min(8,p.getPersistentData().getInt(KEY)));}
    private static void setStage(ServerPlayer p,int value){
        p.getPersistentData().putInt(KEY,Math.max(0,Math.min(8,value))); show(p);
    }
    public static void show(ServerPlayer p){
        int current=stage(p);
        p.sendSystemMessage(Component.literal("§6§lЖУРНАЛ ЗАДАНИЙ"));
        p.sendSystemMessage(Component.literal("§7Этап "+Math.min(current+1,9)+"/9"));
        p.sendSystemMessage(Component.literal((current==8?"§a":"§e")+OBJECTIVES[current]));
        if(current==1){
            int found=Integer.bitCount(p.getPersistentData().getInt("ourhistory_city_discoveries")&ALL_CITY_LANDMARKS);
            p.sendSystemMessage(Component.literal("§7Исследовано мест города: "+found+"/4"));
        }
    }
    private static void complete(ServerPlayer p,String message){
        p.sendSystemMessage(Component.literal("§a✓ "+message)); setStage(p,stage(p)+1);
    }
    public static void onCityBuilt(ServerPlayer p){
        if(stage(p)==0) {
            p.getPersistentData().putInt("ourhistory_city_discoveries",0);
            complete(p,"Город стал твоей базой. Исследуй его четыре главные точки.");
        }
    }
    public static void onCityDiscovery(ServerPlayer p,int bit,String name){
        if(stage(p)!=1)return;
        int mask=p.getPersistentData().getInt("ourhistory_city_discoveries");
        if((mask&bit)!=0){p.sendSystemMessage(Component.literal("§7Ты уже исследовал это место: "+name+"."));return;}
        mask|=bit;p.getPersistentData().putInt("ourhistory_city_discoveries",mask);
        p.sendSystemMessage(Component.literal("§b§lНОВАЯ ЛОКАЦИЯ: §f"+name));
        p.sendSystemMessage(Component.literal("§7"+Integer.bitCount(mask&ALL_CITY_LANDMARKS)+"/4 районов исследовано."));
        if((mask&ALL_CITY_LANDMARKS)==ALL_CITY_LANDMARKS)complete(p,"Ты изучил основные районы города. Теперь найди Матвея.");
    }
    /** Optional school-campus discoveries remain separate from the main city exploration chain. */
    public static void onSchoolDiscovery(ServerPlayer p,int bit,String name){
        p.sendSystemMessage(Component.literal("§bИсследована дополнительная локация школы: §f"+name));
    }
    /** Kept for the optional school-campus generator; it no longer starts the main campaign. */
    public static void onCampusBuilt(ServerPlayer p){
        p.sendSystemMessage(Component.literal("§7Школьный корпус — дополнительная локация города. Главный сюжет начинается в /ohcity."));
    }
    public static void onNpcTalk(ServerPlayer p,String npcId,boolean sneaking){
        int current=stage(p);
        if(current==2&&"matvey".equals(npcId))complete(p,"Первое знакомство вспомнили вместе с Матвеем.");
        else if((current==3||current==5)&&"evelina".equals(npcId)&&!sneaking)
            complete(p,current==3?"Вы поговорили с Эвелиной.":"Вы вспомнили, как стали чаще общаться после пересадки.");
        else if(current==6&&"evelina".equals(npcId)&&sneaking)complete(p,"Момент доверия отмечен.");
    }
    public static void onPhoneOpened(ServerPlayer p){if(stage(p)==4)complete(p,"Контакты и переписки стали частью вашей истории.");}
    public static void onJournalOpened(ServerPlayer p){
        if(stage(p)==7){
            complete(p,"Глава о признании пройдена. На этом известная история заканчивается.");
            StoryProgress.setChapter(p,StoryScenes.SCENES.length-1);
            p.sendSystemMessage(Component.literal("§d12 декабря · 14:16 — сообщение Эвелины. 14:17 — ответ Толи: «Давай»."));
        }
    }
    @SubscribeEvent public static void register(RegisterCommandsEvent event){
        event.getDispatcher().register(Commands.literal("ohquest").executes(ctx->{show(ctx.getSource().getPlayerOrException());return 1;})
            .then(Commands.literal("restart").executes(ctx->{
                ServerPlayer p=ctx.getSource().getPlayerOrException();setStage(p,0);
                p.getPersistentData().putInt("ourhistory_city_discoveries",0);
                p.sendSystemMessage(Component.literal("§7Прогресс заданий перезапущен. Прогресс глав дневника не изменён."));return 1;
            })));
    }
}