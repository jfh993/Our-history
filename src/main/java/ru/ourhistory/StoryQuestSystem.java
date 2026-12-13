package ru.ourhistory;

import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Campaign milestones based on known story events, without inventing new real-life events. */
@Mod.EventBusSubscriber(modid = OurHistoryMod.MOD_ID)
public final class StoryQuestSystem {
    private static final String KEY = "ourhistory_quest_stage";
    private static final int ALL_SCHOOL_LOCATIONS = 15;
    private static final String[] OBJECTIVES = {
        "Построй школьный кампус командой /ohschool.",
        "Исследуй четыре места: библиотеку, кабинет, спортзал и школьный двор.",
        "Поговори с Матвеем о самом первом знакомстве.",
        "Найди Эвелину и поговори с ней.",
        "Открой смартфон: в истории появляются Telegram и MAX.",
        "Снова поговори с Эвелиной — после пересадки вы стали общаться чаще.",
        "Обними Эвелину, чтобы отметить момент доверия.",
        "Открой дневник и переживи главу о признании 12 декабря.",
        "Кампания завершена. История останавливается на признании."
    };
    private StoryQuestSystem() {}

    private static int stage(ServerPlayer p) { return Math.max(0, Math.min(8, p.getPersistentData().getInt(KEY))); }
    private static void setStage(ServerPlayer p, int value) {
        p.getPersistentData().putInt(KEY, Math.max(0, Math.min(8, value)));
        show(p);
    }
    public static void show(ServerPlayer p) {
        int current=stage(p);
        p.sendSystemMessage(Component.literal("§6§lЖУРНАЛ ЗАДАНИЙ"));
        p.sendSystemMessage(Component.literal("§7Этап "+Math.min(current+1,9)+"/9"));
        p.sendSystemMessage(Component.literal((current==8?"§a":"§e")+OBJECTIVES[current]));
        if(current==1) {
            int found=Integer.bitCount(p.getPersistentData().getInt("ourhistory_school_discoveries") & ALL_SCHOOL_LOCATIONS);
            p.sendSystemMessage(Component.literal("§7Исследовано локаций: "+found+"/4"));
        }
    }
    private static void complete(ServerPlayer p,String message) {
        p.sendSystemMessage(Component.literal("§a✓ "+message));
        setStage(p,stage(p)+1);
    }
    public static void onCampusBuilt(ServerPlayer p) {
        p.getPersistentData().putInt("ourhistory_school_discoveries",0);
        if(stage(p)==0) complete(p,"Кампус готов. Теперь исследуй четыре отмеченные локации.");
    }
    public static void onSchoolDiscovery(ServerPlayer p,int bit,String name) {
        if(stage(p)!=1) return;
        int mask=p.getPersistentData().getInt("ourhistory_school_discoveries");
        if((mask&bit)!=0) { p.sendSystemMessage(Component.literal("§7Ты уже осмотрел это место: "+name+".")); return; }
        mask|=bit; p.getPersistentData().putInt("ourhistory_school_discoveries",mask);
        p.sendSystemMessage(Component.literal("§b§lМЕСТО ИССЛЕДОВАНО: §f"+name));
        p.sendSystemMessage(Component.literal("§7"+Integer.bitCount(mask&ALL_SCHOOL_LOCATIONS)+"/4 локаций открыто."));
        if((mask&ALL_SCHOOL_LOCATIONS)==ALL_SCHOOL_LOCATIONS) complete(p,"Ты изучил школьный кампус. Пора поговорить с Матвеем.");
    }
    public static void onNpcTalk(ServerPlayer p,String npcId,boolean sneaking) {
        int current=stage(p);
        if(current==2 && "matvey".equals(npcId)) complete(p,"Первое знакомство вспомнили вместе с Матвеем.");
        else if((current==3||current==5)&&"evelina".equals(npcId)&&!sneaking)
            complete(p,current==3?"Вы поговорили с Эвелиной.":"Вы вспомнили, как стали чаще общаться после пересадки.");
        else if(current==6&&"evelina".equals(npcId)&&sneaking) complete(p,"Момент доверия отмечен.");
    }
    public static void onPhoneOpened(ServerPlayer p) {
        if(stage(p)==4) complete(p,"Контакты и переписки стали частью вашей истории.");
    }
    public static void onJournalOpened(ServerPlayer p) {
        if(stage(p)==7) {
            complete(p,"Глава о признании пройдена. На этом известная история заканчивается.");
            StoryProgress.setChapter(p,StoryScenes.SCENES.length-1);
            p.sendSystemMessage(Component.literal("§d12 декабря · 14:16 — сообщение Эвелины. 14:17 — ответ Толи: «Давай»."));
        }
    }
    @SubscribeEvent public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("ohquest").executes(ctx->{show(ctx.getSource().getPlayerOrException());return 1;})
            .then(Commands.literal("restart").executes(ctx->{
                ServerPlayer p=ctx.getSource().getPlayerOrException(); setStage(p,0);
                p.getPersistentData().putInt("ourhistory_school_discoveries",0);
                p.sendSystemMessage(Component.literal("§7Прогресс заданий перезапущен. Прогресс глав дневника не изменён."));
                return 1;
            })));
    }
}