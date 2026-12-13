package ru.ourhistory;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class StoryProgress {
    private static final String ROOT = "ourhistory";
    private StoryProgress() {}

    private static CompoundTag data(ServerPlayer player) {
        CompoundTag root = player.getPersistentData();
        if (!root.contains(ROOT)) root.put(ROOT, new CompoundTag());
        return root.getCompound(ROOT);
    }

    public static int chapter(ServerPlayer player) { return data(player).getInt("chapter"); }
    public static int trust(ServerPlayer player) { return data(player).getInt("trust"); }
    public static int hugs(ServerPlayer player) { return data(player).getInt("hugs"); }

    public static void addTrust(ServerPlayer player, int amount) {
        CompoundTag tag = data(player);
        tag.putInt("trust", Math.max(0, Math.min(100, tag.getInt("trust") + amount)));
    }

    public static void addHug(ServerPlayer player) {
        CompoundTag tag = data(player);
        tag.putInt("hugs", tag.getInt("hugs") + 1);
        addTrust(player, 2);
        player.sendSystemMessage(Component.literal("§dОбнимашки. Доверие: " + trust(player) + "/100"));
    }

    public static void setChapter(ServerPlayer player, int chapter) {
        int safeChapter = Math.max(0, Math.min(StoryScenes.SCENES.length - 1, chapter));
        CompoundTag tag = data(player);
        tag.putInt("chapter", safeChapter);
        tag.putBoolean("started", true);
        show(player);
    }

    public static void advance(ServerPlayer player) {
        CompoundTag tag = data(player);
        if (!tag.getBoolean("started")) {
            tag.putBoolean("started", true);
            show(player);
            return;
        }
        int current = chapter(player);
        if (current >= StoryScenes.SCENES.length - 1) {
            player.sendSystemMessage(Component.literal("§dЭто последняя известная глава. История пока заканчивается после признания."));
            return;
        }
        tag.putInt("chapter", current + 1);
        show(player);
    }

    public static void show(ServerPlayer player) {
        StoryScenes.Scene scene = StoryScenes.SCENES[Math.min(chapter(player), StoryScenes.SCENES.length - 1)];
        player.sendSystemMessage(Component.literal("§6§l" + scene.title()));
        for (String line : scene.lines()) player.sendSystemMessage(Component.literal("§f" + line));
        player.sendSystemMessage(Component.literal("§7Глава " + (chapter(player) + 1) + "/" + StoryScenes.SCENES.length
                + " · Доверие: " + trust(player) + "/100 · Обнимашки: " + hugs(player)));
    }
}
