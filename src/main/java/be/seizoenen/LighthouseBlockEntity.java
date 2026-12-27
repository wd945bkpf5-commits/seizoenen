package be.seizoenen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Een draaiende lichtstraal, 's nachts en bij onweer. */
public class LighthouseBlockEntity extends BlockEntity {
    public LighthouseBlockEntity(BlockPos pos, BlockState state) {
        super(Seizoenen.VUURTOREN_BE.get(), pos, state);
    }

    static void tick(Level level, BlockPos pos, BlockState state, LighthouseBlockEntity lamp) {
        if (level.getGameTime() % 2 != 0 || !(level.isNight() || level.isThundering())) return;
        double angle = level.getGameTime() / 20.0;
        for (int d = 2; d <= 40; d += 2) {
            for (ServerPlayer p : ((ServerLevel) level).players()) {
                ((ServerLevel) level).sendParticles(p, ParticleTypes.END_ROD, true,
                        pos.getX() + 0.5 + Math.cos(angle) * d, pos.getY() + 0.5,
                        pos.getZ() + 0.5 + Math.sin(angle) * d, 1, 0, 0, 0, 0);
            }
        }
    }
}
