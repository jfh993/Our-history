package ru.ourhistory;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = OurHistoryMod.MOD_ID)
public final class StoryCutsceneController {
    private static final Map<UUID, Playback> PLAYBACKS = new HashMap<>();
    private StoryCutsceneController() {}

    private static final class Playback {
        int scene;
        int line;
        int ticks;
        Playback(int scene) { this.scene = scene; }
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("ohscene")
            .executes(ctx -> start(ctx.getSource().getPlayerOrException(), -1))
            .then(Commands.argument("chapter", IntegerArgumentType.integer(1, StoryScenes.SCENES.length))
                .executes(ctx -> start(ctx.getSource().getPlayerOrException(),
                    IntegerArgumentType.getInteger(ctx, "chapter") - 1))));
    }

    private static int start(ServerPlayer player, int requested) {
        int scene = requested < 0 ? StoryProgress.chapter(player) : requested;
        PLAYBACKS.put(player.getUUID(), new Playback(scene));
        player.sendSystemMessage(Component.literal("§6§l▶ КАТ-СЦЕНА: " + StoryScenes.SCENES[scene].title()));
        player.sendSystemMessage(Component.literal("§7Реплики будут появляться по очереди. Команда /ohscene запускает главу заново."));
        return 1;
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        Playback playback = PLAYBACKS.get(player.getUUID());
        if (playback == null) return;
        if (++playback.ticks < 45) return;
        playback.ticks = 0;

        StoryScenes.Scene scene = StoryScenes.SCENES[playback.scene];
        String[] lines = scene.lines();
        if (playback.line >= lines.length) {
            PLAYBACKS.remove(player.getUUID());
            player.sendSystemMessage(Component.literal("§6§l■ Конец кат-сцены"));
            return;
        }
        player.sendSystemMessage(Component.literal("§f" + lines[playback.line]));
        playback.line++;
    }
}
