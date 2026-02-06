package com.devdroggy.simplegrave;

import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraft.world.item.BlockItem;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, SimpleGrave.MODID);

    public static final RegistryObject<Item> OBITUARY = ITEMS.register("obituary",
            () -> new ObituaryItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> GRAVE_BLOCK_ITEM = ITEMS.register("grave_block",
            () -> new BlockItem(ModBlocks.GRAVE_BLOCK.get(), new Item.Properties()));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}