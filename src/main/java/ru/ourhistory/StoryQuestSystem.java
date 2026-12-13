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
    private static final String[] OBJECTIVES = {
        "Построй школьный кампус командой /ohschool и осмотрись.",
        "Поговори с Матвеем о самом первом знакомстве.",
        "Найди Эвелину и поговори с ней.",
        "Открой смартфон: в истории появляются Telegram и MAX.",
        "Снова поговори с Эвелиной — после пересадки вы стали общаться чаще.",
        "Обними Эвелину, чтобы отметить момент доверия.",
        "Открой дневник и переживи главу о признании 12 декабря.",
        "Кампания завершена. История останавливается на признании."
    };

    private StoryQuestSystem() {}

    private static int stage(ServerPlayer player) {
        return Math.max(0, Math.min(7, player.getPersistentData().getInt(KEY)));
    }

    private static void setStage(ServerPlayer player, int value) {
        player.getPersistentData().putInt(KEY, Math.max(0, Math.min(7, value)));
        show(player);
    }

    public static void show(ServerPlayer player) {
        int current = stage(player);
        player.sendSystemMessage(Component.literal("§6§lЖУРНАЛ ЗАДАНИЙ"));
        player.sendSystemMessage(Component.literal("§7Этап " + Math.min(current + 1, 8) + "/8"));
        player.sendSystemMessage(Component.literal((current == 7 ? "§a" : "§e") + OBJECTIVES[current]));
    }

    private static void complete(ServerPlayer player, String message) {
        player.sendSystemMessage(Component.literal("§a✓ " + message));
        setStage(player, stage(player) + 1);
    }

    public static void onCampusBuilt(ServerPlayer player) {
        if (stage(player) == 0) complete(player, "Школьный кампус готов. Осмотрись и познакомься с его локациями.");
    }

    public static void onNpcTalk(ServerPlayer player, String npcId, boolean sneaking) {
        int current = stage(player);
        if (current == 1 && "matvey".equals(npcId)) {
            complete(player, "Первое знакомство вспомнили вместе с Матвеем.");
        } else if ((current == 2 || current == 4) && "evelina".equals(npcId) && !sneaking) {
            complete(player, current == 2
                    ? "Вы поговорили с Эвелиной."
                    : "Вы вспомнили, как стали чаще общаться после пересадки.");
        } else if (current == 5 && "evelina".equals(npcId) && sneaking) {
            complete(player, "Момент доверия отмечен.");
        }
    }

    public static void onPhoneOpened(ServerPlayer player) {
        if (stage(player) == 3) complete(player, "Контакты и переписки стали частью вашей истории.");
    }

    public static void onJournalOpened(ServerPlayer player) {
        if (stage(player) == 6) {
            complete(player, "Глава о признании пройдена. На этом известная история заканчивается.");
            StoryProgress.setChapter(player, StoryScenes.SCENES.length - 1);
            player.sendSystemMessage(Component.literal("§d12 декабря · 14:16 — сообщение Эвелины. 14:17 — ответ Толи: «Давай»."));
        }
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("ohquest")
            .executes(ctx -> {
                show(ctx.getSource().getPlayerOrException());
                return 1;
            })
            .then(Commands.literal("restart").executes(ctx -> {
                ServerPlayer player = ctx.getSource().getPlayerOrException();
                setStage(player, 0);
                player.sendSystemMessage(Component.literal("§7Прогресс заданий перезапущен. Прогресс глав дневника не изменён."));
                return 1;
            })));
    }
}
