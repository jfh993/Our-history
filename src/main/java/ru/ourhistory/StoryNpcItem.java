package ru.ourhistory;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class StoryNpcItem extends Item {
    private final String npcId;
    private final String npcName;

    public StoryNpcItem(Properties properties, String npcId, String npcName) {
        super(properties);
        this.npcId = npcId;
        this.npcName = npcName;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(level instanceof ServerLevel serverLevel)) return InteractionResult.PASS;

        Villager npc = new Villager(net.minecraft.world.entity.EntityType.VILLAGER, level);
        npc.moveTo(context.getClickedPos().relative(context.getClickedFace()).above(), 0.0F, 0.0F);
        npc.setCustomName(Component.literal(npcName));
        npc.setCustomNameVisible(true);
        npc.setPersistenceRequired();
        npc.getPersistentData().putString("ourhistory_npc", npcId);
        npc.getPersistentData().putInt("ourhistory_dialogue", 0);
        serverLevel.addFreshEntity(npc);

        if (context.getPlayer() != null) {
            context.getPlayer().displayClientMessage(Component.literal("§dПерсонаж " + npcName + " появился в мире."), true);
            if (!context.getPlayer().getAbilities().instabuild) context.getItemInHand().shrink(1);
        }
        return InteractionResult.CONSUME;
    }
}
