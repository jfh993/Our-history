package ru.ourhistory;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class StoryProgress {
    private static final String ROOT = "ourhistory";
    private static final String CHAPTER = "chapter";
    private static final String TRUST = "trust";
    private static final String HUGS = "hugs";
    private StoryProgress() {}

    private static CompoundTag data(ServerPlayer player) {
        CompoundTag root = player.getPersistentData();
        if (!root.contains(ROOT)) root.put(ROOT, new CompoundTag());
        return root.getCompound(ROOT);
    }

    public static int chapter(ServerPlayer player) { return data(player).getInt(CHAPTER); }
    public static int trust(ServerPlayer player) { return data(player).getInt(TRUST); }
    public static int hugs(ServerPlayer player) { return data(player).getInt(HUGS); }

    public static void addTrust(ServerPlayer player, int amount) {
        CompoundTag tag = data(player);
        tag.putInt(TRUST, Math.max(0, Math.min(100, tag.getInt(TRUST) + amount)));
    }

    public static void addHug(ServerPlayer player) {
        CompoundTag tag = data(player);
        tag.putInt(HUGS, tag.getInt(HUGS) + 1);
        addTrust(player, 2);
        player.sendSystemMessage(Component.literal("§dОбнимашки. §7Доверие: " + trust(player) + "/100"));
    }

    public static void advanceChapter(ServerPlayer player) {
        CompoundTag tag = data(player);
        int current = tag.getInt(CHAPTER);
        if (current >= StoryScenes.SCENES.length - 1) {
            player.sendSystemMessage(Component.literal("§dЭта глава пока последняя. §7История остановилась на известных событиях после признания."));
            return;
        }
        tag.putInt(CHAPTER, current + 1);
        showCurrentScene(player);
    }

    public static void showCurrentScene(ServerPlayer player) {
        int index = Math.min(chapter(player), StoryScenes.SCENES.length - 1);
        StoryScenes.Scene scene = StoryScenes.SCENES[index];
        player.sendSystemMessage(Component.literal("§6§l" + scene.title()));
        for (String line : scene.lines()) player.sendSystemMessage(Component.literal("§f" + line));
        player.sendSystemMessage(Component.literal("§7Глава " + (index + 1) + "/" + StoryScenes.SCENES.length
                + " · Доверие: " + trust(player) + "/100 · Обнимашки: " + hugs(player)));
    }
}
