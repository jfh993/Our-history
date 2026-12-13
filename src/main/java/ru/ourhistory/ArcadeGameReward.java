package ru.ourhistory;
import net.minecraft.server.level.ServerPlayer;
public final class ArcadeGameReward {
    private ArcadeGameReward() {}
    public static void win(ServerPlayer player) { StoryProgress.addTrust(player, 5); }
}
