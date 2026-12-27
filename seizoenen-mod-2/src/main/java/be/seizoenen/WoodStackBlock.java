package be.seizoenen;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public class WoodStackBlock extends BaseEntityBlock {
    public static final BooleanProperty DROOG = BooleanProperty.create("droog");

    public WoodStackBlock(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(DROOG, false));
    }

    @Override
    protected MapCodec<WoodStackBlock> codec() { return simpleCodec(WoodStackBlock::new); }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DROOG);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new WoodStackBlockEntity(pos, state); }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, Seizoenen.HOUTSTAPEL_BE.get(), WoodStackBlockEntity::tick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof WoodStackBlockEntity stack) {
            player.displayClientMessage(Component.literal(state.getValue(DROOG)
                    ? "Dit hout is droog." : "Droogt: " + stack.percent(level) + "%"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
