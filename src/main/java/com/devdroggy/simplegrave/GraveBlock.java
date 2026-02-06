package com.devdroggy.simplegrave;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class GraveBlock extends BaseEntityBlock {
    public static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 14, 14);

    public GraveBlock(Properties properties) { super(properties); }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return SHAPE; }

    @Override
    public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new GraveBlockEntity(pos, state); }

    // กรณี 1: คลิกขวา (เราต้องสั่งทุบเอง -> ส่ง true)
    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof GraveBlockEntity grave) {
                // เช็ค Config เจ้าของ และ Sneak เหมือนเดิม...
                if (SimpleGraveConfig.OWNER_ONLY_BREAK.get() && !grave.isOwner(player)) {
                    player.displayClientMessage(Component.literal("This is not your grave!"), true);
                    return InteractionResult.FAIL;
                }

                if (SimpleGraveConfig.SNEAK_TO_COLLECT.get()) {
                    if (player.isShiftKeyDown()) {
                        grave.restoreItems(player, true); // <--- แก้เป็น true (ทุบเลย)
                    } else {
                        player.displayClientMessage(Component.literal("Sneak + Right Click to retrieve items."), true);
                    }
                } else {
                    grave.restoreItems(player, true); // <--- แก้เป็น true
                }
            }
        }
        return InteractionResult.SUCCESS;
    }

    // กรณี 2: ทุบด้วยมือ (เกมกำลังจะทุบให้ -> ส่ง false)
    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof GraveBlockEntity grave) {
                // เช็ค Config ว่าเจ้าของเท่านั้นที่ทุบได้ไหม (ถ้าจะเคร่งครัด)
                if (SimpleGraveConfig.OWNER_ONLY_BREAK.get() && !grave.isOwner(player)) {
                    // ถ้าไม่ใช่เจ้าของ แต่อยากทุบ -> อาจจะแค่แจ้งเตือน แต่ในฟังก์ชันนี้ห้ามการทุบยาก
                    // ปกติถ้าจะห้ามทุบต้องใช้ Event BreakEvent ครับ
                    // แต่ในที่นี้เราแค่สั่งคืนของแบบ "ไม่ทำลายซ้ำ"
                }

                // คืนของ แต่ "ไม่ต้องสั่ง destroyBlock ซ้ำ" เพราะเกมกำลังจะทุบให้แล้ว
                grave.restoreItems(player, false); // <--- แก้เป็น false
            }
        }
        super.playerWillDestroy(level, pos, state, player);
    }
}