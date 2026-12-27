package be.seizoenen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** Zeestormen, drijfijs en aangespoelde tonnen. */
public class Sea {
    private static boolean wasThundering;

    static void tick(Level l) {
        if (!(l instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) return;
        boolean thunder = level.isThundering();
        if (wasThundering && !thunder) {
            for (ServerPlayer p : level.players()) washAshore(level, p);
        }
        wasThundering = thunder;
        Season season = Season.of(level);

        for (ServerPlayer p : level.players()) {
            boolean atSea = level.getBiome(p.blockPosition()).is(BiomeTags.IS_OCEAN);
            if (atSea && thunder) storm(level, p);
            // op zee steekt vaker een storm op
            if (atSea && !thunder && level.getGameTime() % 20 == 0 && level.random.nextInt(400) == 0
                    && level.getGameRules().getBoolean(GameRules.RULE_WEATHER_CYCLE)) {
                level.setWeatherParameters(0, 2400 + level.random.nextInt(2400), true, true);
                p.displayClientMessage(Component.literal("De zee wordt ruw: er komt een storm!"), false);
            }
            if (level.getGameTime() % 10 == 0) driftIce(level, p, season);
        }
    }

    private static void storm(ServerLevel level, ServerPlayer p) {
        if (level.getGameTime() % 3 == 0) {   // schuimkoppen
            for (int i = 0; i < 12; i++) {
                BlockPos column = p.blockPosition().offset(level.random.nextInt(33) - 16, 0, level.random.nextInt(33) - 16);
                if (!level.isLoaded(column)) continue;
                BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, column);
                if (!level.getBlockState(top.below()).is(Blocks.WATER)) continue;
                level.sendParticles(ParticleTypes.SPLASH, top.getX(), top.getY() + 0.3, top.getZ(), 20, 1, 0.4, 1, 0.1);
                level.sendParticles(ParticleTypes.CLOUD, top.getX(), top.getY() + 0.2, top.getZ(), 1, 0.5, 0.1, 0.5, 0.02);
            }
        }
        if (p.isCreative() || p.isSpectator() || level.getGameTime() % 100 != 0) return;
        if (level.random.nextInt(4) == 0) {   // blikseminslag in de buurt
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
            if (bolt != null) {
                BlockPos column = p.blockPosition().offset(level.random.nextInt(25) - 12, 0, level.random.nextInt(25) - 12);
                bolt.moveTo(Vec3.atBottomCenterOf(level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, column)));
                level.addFreshEntity(bolt);
            }
        }
        if (p.getVehicle() instanceof Boat && level.random.nextInt(8) == 0) {
            p.stopRiding();
            p.displayClientMessage(Component.literal("Een grote golf gooit je uit je boot!"), false);
        }
    }

    private static void driftIce(ServerLevel level, ServerPlayer p, Season season) {
        if (season != Season.WINTER && season != Season.ZOMER) return;
        for (int i = 0; i < 4; i++) {
            BlockPos column = p.blockPosition().offset(level.random.nextInt(97) - 48, 0, level.random.nextInt(97) - 48);
            if (!level.isLoaded(column) || !level.getBiome(column).is(BiomeTags.IS_OCEAN)) continue;
            BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, column).below();
            float temp = level.getBiome(top).value().getBaseTemperature();
            if (temp <= 0.15f || temp >= 0.8f) continue;   // niet in bevroren of warme zeeen
            if (season == Season.WINTER && level.random.nextInt(8) == 0
                    && level.getBlockState(top).is(Blocks.WATER) && level.getFluidState(top).isSource()) {
                level.setBlockAndUpdate(top, Blocks.ICE.defaultBlockState());
            } else if (season == Season.ZOMER && level.getBlockState(top).is(Blocks.ICE)) {
                level.setBlockAndUpdate(top, Blocks.WATER.defaultBlockState());
            }
        }
    }

    /** Na een storm kan er een ton op het strand liggen. */
    private static void washAshore(ServerLevel level, ServerPlayer p) {
        for (int i = 0; i < 60; i++) {
            BlockPos column = p.blockPosition().offset(level.random.nextInt(65) - 32, 0, level.random.nextInt(65) - 32);
            if (!level.isLoaded(column) || !level.getBiome(column).is(BiomeTags.IS_BEACH)) continue;
            BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, column);
            if (!level.getBlockState(top).isAir() || !level.getBlockState(top.below()).is(BlockTags.SAND)) continue;
            level.setBlockAndUpdate(top, Blocks.BARREL.defaultBlockState());
            if (level.getBlockEntity(top) instanceof BarrelBlockEntity barrel) {
                barrel.setItem(4, new ItemStack(Items.COD, 2 + level.random.nextInt(4)));
                barrel.setItem(12, new ItemStack(Items.IRON_INGOT, 1 + level.random.nextInt(3)));
                barrel.setItem(14, new ItemStack(Seizoenen.DROOG_HOUT.get(), 4));
                if (level.random.nextInt(5) == 0) barrel.setItem(22, new ItemStack(Items.EMERALD, 3));
            }
            p.displayClientMessage(Component.literal("Er is iets aangespoeld op het strand."), false);
            return;
        }
    }
}
