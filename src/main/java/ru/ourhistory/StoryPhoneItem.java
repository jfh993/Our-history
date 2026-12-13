package ru.ourhistory;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class StoryPhoneItem extends Item {
    public StoryPhoneItem(Properties properties) { super(properties); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            StoryQuestSystem.onPhoneOpened(serverPlayer);
            serverPlayer.sendSystemMessage(Component.literal("§b§lСмартфон"));
            serverPlayer.sendSystemMessage(Component.literal("§7Telegram · MAX · Галерея · Мини-игры"));
            serverPlayer.sendSystemMessage(Component.literal("§fИстория контактов: сначала Telegram, затем MAX."));
            serverPlayer.sendSystemMessage(Component.literal("§7Полноценные графические приложения и мини-игры ещё находятся в разработке."));
            serverPlayer.sendSystemMessage(Component.literal("§dДоверие: " + StoryProgress.trust(serverPlayer) + "/100"));
            serverPlayer.sendSystemMessage(Component.literal("§7Текущая цель: /ohquest"));
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }
}
