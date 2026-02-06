package com.devdroggy.simplegrave;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeModeTabs {
    // สร้าง Register สำหรับ Creative Tabs
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SimpleGrave.MODID);

    // สร้าง Tab ใหม่
    public static final RegistryObject<CreativeModeTab> SIMPLEGRAVE_TAB = CREATIVE_MODE_TABS.register("simplegrave_tab",
            () -> CreativeModeTab.builder()
                    // 1. ตั้งไอคอนให้ Tab (ใช้รูปหลุมศพ)
                    .icon(() -> new ItemStack(ModBlocks.GRAVE_BLOCK.get()))

                    // 2. ตั้งชื่อ Title (เดี๋ยวไปเขียนคำแปลใน en_us.json)
                    .title(Component.translatable("creativetab.simplegrave_tab"))

                    // 3. ใส่ไอเทมที่จะให้โชว์ในหน้านี้
                    .displayItems((pParameters, pOutput) -> {
                        // เช็คว่าลงทะเบียนไอเทมหลุมศพใน ModItems แล้วหรือยัง (จากขั้นตอนที่แล้ว)
                        pOutput.accept(ModItems.GRAVE_BLOCK_ITEM.get());
                        pOutput.accept(ModItems.OBITUARY.get());
                    })
                    .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}