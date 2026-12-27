package be.seizoenen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Herfststormen en winterlawines. */
public class Weather {
    private static class Avalanche {
        final ServerLevel level;
        Vec3 pos;
        final Vec3 dir;
        int age;

        Avalanche(ServerLevel level, Vec3 pos, Vec3 dir) {
            this.level = level;
            this.pos = pos;
            this.dir = dir;
        }
    }

    private static final List<Avalanche> ACTIVE = new ArrayList<>();

    static void tick(Level l) {
        if (!(l instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) return;
        Season season = Season.of(level);
        if (season == Season.HERFST) storm(level);
        if (season == Season.WINTER && level.getGameTime() % 200 == 0) {
            for (ServerPlayer player : level.players()) {
                if (!player.isCreative() && !player.isSpectator() && level.random.nextInt(12) == 0) start(level, player);
            }
        }
        if (level.getGameTime() % 3 == 0) {
            ACTIVE.removeIf(a -> a.level == level && !move(a));
        }
    }

    private static void storm(ServerLevel level) {
        if (!level.isThundering()) {
            if (level.getGameTime() % 20 == 0 && level.getGameRules().getBoolean(GameRules.RULE_WEATHER_CYCLE)
                    && level.random.nextInt(600) == 0) {
                level.setWeatherParameters(0, 2400 + level.random.nextInt(3600), true, true);
                for (ServerPlayer p : level.players()) {
                    p.displayClientMessage(Component.literal("Er steekt een herfststorm op!"), false);
                }
            }
            return;
        }
        double angle = level.getDayTime() / 3000.0;   // de wind draait langzaam
        for (ServerPlayer p : level.players()) {
            if (level.getGameTime() % 4 == 0 && !p.isCreative() && !p.isSpectator() && outside(level, p)) {
                double force = level.getGameTime() % 100 < 30 ? 0.09 : 0.02;   // rukwinden
                p.push(Math.cos(angle) * force, 0, Math.sin(angle) * force);
                p.hurtMarked = true;
            }
            for (int i = 0; i < 4; i++) {
                BlockPos column = p.blockPosition().offset(level.random.nextInt(65) - 32, 0, level.random.nextInt(65) - 32);
                if (!level.isLoaded(column)) continue;
                BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, column).below();
                BlockState s = level.getBlockState(top);
                if (s.getBlock() instanceof LeavesBlock && !s.getValue(LeavesBlock.PERSISTENT)
                        && level.random.nextInt(8) == 0) {
                    level.destroyBlock(top, false);
                }
            }
        }
    }

    private static boolean outside(ServerLevel level, LivingEntity e) {
        BlockPos p = BlockPos.containing(e.getEyePosition());
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING, p.getX(), p.getZ()) <= p.getY();
    }

    /** Zoekt een besneeuwde helling boven de speler. */
    private static void start(ServerLevel level, ServerPlayer player) {
        for (int i = 0; i < 30; i++) {
            BlockPos column = player.blockPosition().offset(level.random.nextInt(61) - 30, 0, level.random.nextInt(61) - 30);
            if (!level.isLoaded(column)) continue;
            BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, column);
            if (top.getY() < player.getY() + 10) continue;
            BlockState at = level.getBlockState(top), below = level.getBlockState(top.below());
            if (!at.is(Blocks.SNOW) && !below.is(Blocks.SNOW) && !below.is(Blocks.SNOW_BLOCK) && !below.is(Blocks.POWDER_SNOW)) continue;

            Vec3 from = Vec3.atBottomCenterOf(top);
            Vec3 dir = player.position().subtract(from).multiply(1, 0, 1);
            if (dir.lengthSqr() < 64) continue;
            ACTIVE.add(new Avalanche(level, from, dir.normalize()));
            level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER,
                    SoundSource.WEATHER, 1f, 0.5f);
            player.displayClientMessage(Component.literal("LAWINE! Zoek dekking of ga opzij!"), false);
            return;
        }
    }

    /** Geeft false als de lawine gestopt is. */
    private static boolean move(Avalanche a) {
        ServerLevel level = a.level;
        BlockPos next = BlockPos.containing(a.pos.add(a.dir));
        if (++a.age > 70 || !level.isLoaded(next)) return false;
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, next.getX(), next.getZ());
        if (y > a.pos.y + 1) return false;   // botst tegen een muur of tegenhelling
        a.pos = new Vec3(a.pos.x + a.dir.x, y, a.pos.z + a.dir.z);

        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SNOW_BLOCK.defaultBlockState()),
                a.pos.x, a.pos.y + 1, a.pos.z, 120, 2.5, 1, 2.5, 0.2);
        level.sendParticles(ParticleTypes.CLOUD, a.pos.x, a.pos.y + 1.5, a.pos.z, 20, 2.5, 1, 2.5, 0.05);
        if (a.age % 8 == 0) {
            level.playSound(null, BlockPos.containing(a.pos), SoundEvents.SNOW_BREAK, SoundSource.WEATHER, 3f, 0.5f);
        }

        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(a.pos, a.pos).inflate(3, 3, 3))) {
            if (!outside(level, e)) continue;   // onder een dak ben je veilig
            e.push(a.dir.x * 0.6, 0.1, a.dir.z * 0.6);
            e.hurtMarked = true;
            e.hurt(e.damageSources().freeze(), 2);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
        }

        // laat een sneeuwspoor achter
        for (BlockPos p : BlockPos.betweenClosed(-2, 0, -2, 2, 0, 2)) {
            BlockPos column = BlockPos.containing(a.pos).offset(p.getX(), 0, p.getZ());
            if (!level.isLoaded(column) || level.random.nextInt(3) != 0) continue;
            BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, column);
            if (level.getBlockState(top).isAir() && !level.getBlockState(top.below()).is(Seizoenen.SCHOUW.get())
                    && Blocks.SNOW.defaultBlockState().canSurvive(level, top)) {
                level.setBlockAndUpdate(top, Blocks.SNOW.defaultBlockState());
            }
        }
        return true;
    }
}
