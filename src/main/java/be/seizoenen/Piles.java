package be.seizoenen;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Sneeuw en bladeren stapelen op en verdwijnen in de zomer. */
public class Piles {
    private static final int MAX_SNOW = 6;
    private static final int MAX_LEAVES = 4;

    static void tick(Level l) {
        if (!(l instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD
                || level.getGameTime() % 5 != 0) return;
        Season season = Season.of(level);
        if (season == Season.LENTE) return;
        for (Player player : level.players()) {
            for (int i = 0; i < 80; i++) {
                BlockPos column = player.blockPosition().offset(
                        level.random.nextInt(97) - 48, 0, level.random.nextInt(97) - 48);
                if (!level.isLoaded(column)) continue;
                BlockPos top = surface(level, column, Heightmap.Types.MOTION_BLOCKING);
                float biome = level.getBiome(top).value().getBaseTemperature();
                if (biome <= 0.15f || biome >= 1.5f) continue;

                switch (season) {
                    case HERFST -> {
                        BlockPos ground = surface(level, column, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES);
                        // enkel onder een bladerdak
                        if (ground.getY() < top.getY() && level.getBlockState(top.below()).is(BlockTags.LEAVES)) {
                            add(level, ground, Seizoenen.BLADERHOOP.get().defaultBlockState(), MAX_LEAVES);
                        }
                    }
                    case WINTER -> {
                        if (!level.isRaining()) continue;
                        if (level.getBlockState(top).is(Seizoenen.BLADERHOOP.get())) {
                            level.setBlockAndUpdate(top, Blocks.SNOW.defaultBlockState());
                        } else {
                            add(level, top, Blocks.SNOW.defaultBlockState(), MAX_SNOW);
                        }
                    }
                    case ZOMER -> {
                        melt(level, top);
                        melt(level, surface(level, column, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES));
                    }
                    default -> { }
                }
            }
        }
    }

    /** De plaats van de bovenste laag, of de eerste lege plek erboven de grond. */
    private static BlockPos surface(ServerLevel level, BlockPos column, Heightmap.Types type) {
        BlockPos pos = level.getHeightmapPos(type, column);
        BlockState below = level.getBlockState(pos.below());
        // dikke lagen tellen mee in de heightmap
        return below.getBlock() instanceof SnowLayerBlock ? pos.below() : pos;
    }

    private static void add(ServerLevel level, BlockPos pos, BlockState layer, int max) {
        BlockState now = level.getBlockState(pos);
        if (now.is(layer.getBlock())) {
            int n = now.getValue(SnowLayerBlock.LAYERS);
            if (n < max && level.random.nextBoolean()) {
                level.setBlockAndUpdate(pos, now.setValue(SnowLayerBlock.LAYERS, n + 1));
            }
        } else if (now.isAir() && !level.getBlockState(pos.below()).is(Seizoenen.SCHOUW.get())
                && layer.canSurvive(level, pos)) {
            level.setBlockAndUpdate(pos, layer);
        }
    }

    private static void melt(ServerLevel level, BlockPos pos) {
        BlockState now = level.getBlockState(pos);
        if (!now.is(Blocks.SNOW) && !now.is(Seizoenen.BLADERHOOP.get())) return;
        int n = now.getValue(SnowLayerBlock.LAYERS);
        if (n > 1) level.setBlockAndUpdate(pos, now.setValue(SnowLayerBlock.LAYERS, n - 1));
        else level.removeBlock(pos, false);
    }
}
