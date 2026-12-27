package be.seizoenen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Hout droogt in een seizoen, als het niet nat regent. */
public class WoodStackBlockEntity extends BlockEntity {
    private static final long NEEDED = 24000L * Season.DAYS;
    private long since = -1;

    public WoodStackBlockEntity(BlockPos pos, BlockState state) {
        super(Seizoenen.HOUTSTAPEL_BE.get(), pos, state);
    }

    int percent(Level level) {
        return since < 0 ? 0 : (int) Math.clamp((level.getDayTime() - since) * 100 / NEEDED, 0, 100);
    }

    static void tick(Level level, BlockPos pos, BlockState state, WoodStackBlockEntity stack) {
        if (level.getGameTime() % 100 != 0 || state.getValue(WoodStackBlock.DROOG)) return;
        if (stack.since < 0 || level.isRainingAt(pos.above())) {   // regen: opnieuw beginnen
            stack.since = level.getDayTime();
            stack.setChanged();
        } else if (stack.percent(level) >= 100) {
            level.setBlockAndUpdate(pos, state.setValue(WoodStackBlock.DROOG, true));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putLong("since", since);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        since = tag.contains("since") ? tag.getLong("since") : -1;
    }
}
