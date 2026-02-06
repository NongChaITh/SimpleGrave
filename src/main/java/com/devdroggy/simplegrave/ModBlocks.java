package com.devdroggy.simplegrave;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, SimpleGrave.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, SimpleGrave.MODID);

    // สร้างบล็อกโดยก๊อปปี้คุณสมบัติจากหิน (Stone) แต่ไม่ทึบแสง (noOcclusion) เพื่อให้ Render โมเดลสวยๆ
    public static final RegistryObject<Block> GRAVE_BLOCK = BLOCKS.register("grave_block",
            () -> new GraveBlock(BlockBehaviour.Properties.copy(Blocks.STONE).noOcclusion().strength(2.0f)));

    public static final RegistryObject<BlockEntityType<GraveBlockEntity>> GRAVE_BE = BLOCK_ENTITIES.register("grave_be",
            () -> BlockEntityType.Builder.of(GraveBlockEntity::new, GRAVE_BLOCK.get()).build(null));

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
        BLOCK_ENTITIES.register(eventBus);
    }
}