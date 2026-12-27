package be.seizoenen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

public class StoveBlockEntity extends BlockEntity {
    private static final int MAX_FUEL = 24000;   // 20 minuten
    private static final int CLOGGED = 24000;    // roet waarbij de schouw dicht zit
    private int fuel;
    private int fresh;   // deel van de brandstof dat vers hout is
    private int soot;

    public StoveBlockEntity(BlockPos pos, BlockState state) {
        super(Seizoenen.KACHEL_BE.get(), pos, state);
    }

    boolean addFuel(int ticks, boolean freshWood) {
        if (fuel >= MAX_FUEL) return false;
        int added = Math.min(MAX_FUEL - fuel, ticks);
        fuel += added;
        if (freshWood) fresh += added;
        setChanged();
        return true;
    }

    int seconds() { return fuel / 20; }

    int sootPercent() { return Math.min(100, soot * 100 / CLOGGED); }

    void sweep() {
        soot = 0;
        setChanged();
    }

    /** Minstens 1 schouwblok recht boven de kachel, met open lucht erboven. */
    static boolean hasChimney(Level level, BlockPos stove) {
        if (level.getBlockEntity(stove) instanceof StoveBlockEntity s && s.soot >= CLOGGED) return false;
        BlockPos top = chimneyTop(level, stove);
        return top.getY() > stove.getY() + 1
                && level.getHeight(Heightmap.Types.MOTION_BLOCKING, top.getX(), top.getZ()) <= top.getY();
    }

    private static BlockPos chimneyTop(Level level, BlockPos stove) {
        BlockPos pos = stove.above();
        while (level.getBlockState(pos).is(Seizoenen.SCHOUW.get())) pos = pos.above();
        return pos;
    }

    private static void chimneyFire(Level level, BlockPos stove) {
        for (BlockPos p = stove.above(); level.getBlockState(p).is(Seizoenen.SCHOUW.get()); p = p.above()) {
            BlockPos side = p.relative(Direction.Plane.HORIZONTAL.getRandomDirection(level.random));
            if (level.getBlockState(side).isAir()) {
                level.setBlockAndUpdate(side, BaseFireBlock.getState(level, side));
                return;
            }
        }
    }

    static void tick(Level level, BlockPos pos, BlockState state, StoveBlockEntity stove) {
        boolean lit = stove.fuel > 0;
        if (lit) {
            stove.fuel--;
            if (stove.fresh > 0) {
                stove.fresh--;
                stove.soot += 3;
            } else {
                stove.soot++;
            }
            // lang doorstoken met een volle schouw geeft een schouwbrand
            if (stove.soot > CLOGGED * 3 / 2 && level.getGameTime() % 200 == 0 && level.random.nextInt(4) == 0) {
                chimneyFire(level, pos);
            }
            stove.setChanged();
            if (level.getGameTime() % 10 == 0) {
                boolean ok = hasChimney(level, pos);
                BlockPos out = ok ? chimneyTop(level, pos) : pos.above();
                ((ServerLevel) level).sendParticles(ok ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.LARGE_SMOKE,
                        out.getX() + 0.5, out.getY() + 0.1, out.getZ() + 0.5,
                        ok ? 2 : 8, 0.2, 0.1, 0.2, 0.01);
            }
        }
        if (state.getValue(StoveBlock.LIT) != lit) {
            level.setBlockAndUpdate(pos, state.setValue(StoveBlock.LIT, lit));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("fuel", fuel);
        tag.putInt("fresh", fresh);
        tag.putInt("soot", soot);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        fuel = tag.getInt("fuel");
        fresh = tag.getInt("fresh");
        soot = tag.getInt("soot");
    }
}
