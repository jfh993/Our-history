package ru.ourhistory;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class StoryJournalItem extends Item {
    public StoryJournalItem(Properties properties) { super(properties); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide) {
            player.displayClientMessage(Component.literal("Our History — история Эвелины и Толи"), false);
            player.displayClientMessage(Component.literal("Глава 1: начало дружбы."), false);
            player.displayClientMessage(Component.literal("Ранняя версия проекта: сюжетные сцены и задания ещё в разработке."), false);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }
}
