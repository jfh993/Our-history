package ru.ourhistory;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.Villager;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = OurHistoryMod.MOD_ID)
public final class StoryNpcInteractions {
    private StoryNpcInteractions() {}

    private static final String[][] EVELINA = {
        {"Привет, Толь. Хорошо, что ты подошёл.", "Мне нравится, что мы можем обо всём разговаривать."},
        {"Помнишь, как мы стали лучшими друзьями?", "Сначала переписывались редко, а потом стали общаться намного чаще."},
        {"Мне важно, что я могу тебе доверять.", "Обнимашки — это здорово."}
    };
    private static final String[][] TOLYA = {
        {"Кажется, всё началось с обычного ответа на уроке.", "А теперь у нас целая общая история."},
        {"Я помню тот день, когда мы стали ближе.", "И помню своё «Давай» в 14:17."}
    };
    private static final String[][] MATVEY = {
        {"Вы помните, что Эвелина что-то сказала мне перед первой вашей беседой?", "Толя услышал и ответил. Так всё и закрутилось."}
    };

    @SubscribeEvent
    public static void onNpcInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getLevel() instanceof net.minecraft.server.level.ServerLevel)) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!(event.getTarget() instanceof Villager villager)) return;
        String id = villager.getPersistentData().getString("ourhistory_npc");
        if (id.isEmpty()) return;

        event.setCanceled(true);
        event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        if (event.getHand() == net.minecraft.world.InteractionHand.OFF_HAND) return;

        StoryQuestSystem.onNpcTalk(player, id, player.isShiftKeyDown());

        int index = villager.getPersistentData().getInt("ourhistory_dialogue");
        String[][] lines = switch (id) {
            case "evelina" -> EVELINA;
            case "tolya" -> TOLYA;
            case "matvey" -> MATVEY;
            default -> new String[][]{{"..."}};
        };
        String[] exchange = lines[index % lines.length];
        player.sendSystemMessage(Component.literal("§d§l" + villager.getName().getString()));
        for (String line : exchange) player.sendSystemMessage(Component.literal("§f" + line));
        villager.getPersistentData().putInt("ourhistory_dialogue", index + 1);

        if ("evelina".equals(id) && player.isShiftKeyDown()) {
            StoryProgress.addHug(player);
            player.sendSystemMessage(Component.literal("§dВы обнялись. Это игровая условность, не новая сцена вашей реальной истории."));
        }
    }
}
