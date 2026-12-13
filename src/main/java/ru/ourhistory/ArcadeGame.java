package ru.ourhistory;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Random;

@Mod.EventBusSubscriber(modid = OurHistoryMod.MOD_ID)
public final class ArcadeGame {
    private static final Random RANDOM = new Random();
    private ArcadeGame() {}

    public static void start(ServerPlayer player) {
        int a = RANDOM.nextInt(8) + 2;
        int b = RANDOM.nextInt(8) + 2;
        int answer = a * b;
        player.getPersistentData().putInt("ourhistory_arcade_answer", answer);
        player.getPersistentData().putBoolean("ourhistory_arcade_active", true);
        player.sendSystemMessage(Component.literal("§d§lМини-игра: Быстрый счёт"));
        player.sendSystemMessage(Component.literal("§fСколько будет " + a + " × " + b + "?"));
        player.sendSystemMessage(Component.literal("§7Ответь командой §e/ohanswer ЧИСЛО"));
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("ohanswer")
            .then(Commands.argument("number", IntegerArgumentType.integer(0, 1000))
                .executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    if (!player.getPersistentData().getBoolean("ourhistory_arcade_active")) {
                        player.sendSystemMessage(Component.literal("§7Сначала начни мини-игру, используя игровой билет."));
                        return 0;
                    }
                    int guess = IntegerArgumentType.getInteger(ctx, "number");
                    int answer = player.getPersistentData().getInt("ourhistory_arcade_answer");
                    player.getPersistentData().putBoolean("ourhistory_arcade_active", false);
                    if (guess == answer) {
                        ArcadeGameReward.win(player);
                        player.sendSystemMessage(Component.literal("§aВерно! +5 к доверию. Отличная реакция!"));
                    } else {
                        player.sendSystemMessage(Component.literal("§cНе угадал. Правильный ответ: " + answer + ". Попробуй ещё раз!"));
                    }
                    return 1;
                })));
    }
}
