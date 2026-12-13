package ru.ourhistory;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

@Mod(OurHistoryMod.MOD_ID)
public class OurHistoryMod {
    public static final String MOD_ID = "ourhistory";
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);

    public OurHistoryMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register("story_journal", () -> new StoryJournalItem(new Item.Properties().stacksTo(1)));
        ITEMS.register("story_phone", () -> new StoryPhoneItem(new Item.Properties().stacksTo(1)));
        ITEMS.register("school_blueprint", () -> new SchoolBlueprintItem(new Item.Properties().stacksTo(1)));
        ITEMS.register("arcade_ticket", () -> new ArcadeTicketItem(new Item.Properties().stacksTo(16)));
        ITEMS.register("npc_evelina", () -> new StoryNpcItem(new Item.Properties().stacksTo(16), "evelina", "Эвелина"));
        ITEMS.register("npc_tolya", () -> new StoryNpcItem(new Item.Properties().stacksTo(16), "tolya", "Толя"));
        ITEMS.register("npc_matvey", () -> new StoryNpcItem(new Item.Properties().stacksTo(16), "matvey", "Матвей"));
        ITEMS.register(modBus);
        modBus.addListener(this::addCreative);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            ITEMS.getEntries().forEach(event::accept);
        }
    }
}
