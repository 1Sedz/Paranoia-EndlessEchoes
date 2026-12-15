package cn.blockforge.generated.paranoiaendlessechoes;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

final class EmbeddedDao extends Block {
    private static final MapCodec<EmbeddedDao> CODEC = simpleCodec(EmbeddedDao::new);
    private static final VoxelShape SHAPE = Block.box(5, 0, 5, 11, 16, 11);
    EmbeddedDao(Properties p) { super(p); }
    @Override protected MapCodec<EmbeddedDao> codec() { return CODEC; }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return SHAPE; }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server && level.removeBlock(pos, false)) {
            var dao = GeneratedMod.TANG_DAO.get().getDefaultInstance();
            if (!player.addItem(dao)) player.drop(dao, false);
            server.playSound(null, pos, SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.BLOCKS, .8f, 1.4f);
            if (player instanceof net.minecraft.server.level.ServerPlayer sp) GuideDiscoveries.unlock(sp, "tang_dao");
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
