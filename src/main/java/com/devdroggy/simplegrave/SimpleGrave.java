package com.devdroggy.simplegrave;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(SimpleGrave.MODID)
public class SimpleGrave {
    public static final String MODID = "simplegrave";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SimpleGrave() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus); // ลงทะเบียนไอเทม Obituary

        ModCreativeModeTabs.register(modEventBus);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, SimpleGraveConfig.SPEC);

        MinecraftForge.EVENT_BUS.register(this);
    }
}