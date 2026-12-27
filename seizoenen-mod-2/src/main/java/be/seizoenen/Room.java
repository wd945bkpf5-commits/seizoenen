package be.seizoenen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.*;

/** Zoekt de afgesloten ruimte rond een positie. */
public record Room(List<BlockPos> stoves) {
    private static final int MAX = 1500;

    /** Geeft null als je buiten staat (of de ruimte te groot of open is). */
    public static Room find(Level level, BlockPos start) {
        Set<BlockPos> seen = new HashSet<>();
        Set<BlockPos> stoves = new HashSet<>();
        Deque<BlockPos> todo = new ArrayDeque<>();
        seen.add(start);
        todo.add(start);
        while (!todo.isEmpty()) {
            BlockPos pos = todo.poll();
            for (Direction dir : Direction.values()) {
                BlockPos next = pos.relative(dir);
                if (seen.contains(next)) continue;
                if (!level.isLoaded(next) || level.isOutsideBuildHeight(next)) return null;
                BlockState state = level.getBlockState(next);
                if (state.is(Seizoenen.KACHEL.get())) stoves.add(next);
                if (isWall(level, next, state)) continue;
                seen.add(next);
                if (seen.size() > MAX) return null;
                todo.add(next);
            }
        }
        return new Room(List.copyOf(stoves));
    }

    private static boolean isWall(Level level, BlockPos pos, BlockState state) {
        Block b = state.getBlock();
        if (b instanceof DoorBlock || b instanceof TrapDoorBlock || b instanceof FenceGateBlock) {
            return !state.getValue(BlockStateProperties.OPEN);
        }
        // trappen, platen en ruiten tellen mee als dicht, anders lekt elk dak
        return b instanceof StairBlock || b instanceof SlabBlock || b instanceof IronBarsBlock
                || state.isCollisionShapeFullBlock(level, pos);
    }
}
