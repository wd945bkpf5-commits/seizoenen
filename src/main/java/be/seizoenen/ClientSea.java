package be.seizoenen;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.vehicle.Boat;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Golven en mist: een boot die je zelf bestuurt wordt op je eigen computer bewogen. */
public class ClientSea {
    static void init() {
        ClientWaves.init();
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null || mc.isPaused()) return;
            if (stormAtSea(mc.player.blockPosition())) waves(mc);
            if (mc.player.getVehicle() instanceof Boat boat && stormAtSea(mc.player.blockPosition())) {
                double t = mc.level.getGameTime() / 12.0;
                double bob = boat.onGround() ? 0 : Math.sin(t * 2) * 0.05;
                boat.setDeltaMovement(boat.getDeltaMovement().add(Math.sin(t) * 0.025, bob, Math.cos(t * 0.7) * 0.025));
                boat.setYRot(boat.getYRot() + (float) Math.sin(t * 1.3) * 1.5f);
            }
        });
        NeoForge.EVENT_BUS.addListener((ViewportEvent.RenderFog e) -> {
            if (stormAtSea(e.getCamera().getBlockPosition())) {
                e.setNearPlaneDistance(4);
                e.setFarPlaneDistance(48);
                e.setCanceled(true);   // nodig om de nieuwe afstanden te gebruiken
            }
        });
    }

    /** Rijen schuim die over het water rollen. */
    private static void waves(Minecraft mc) {
        long time = mc.level.getGameTime();
        if (time % 2 != 0) return;
        BlockPos center = mc.player.blockPosition();
        for (int dx = -28; dx <= 28; dx++) {
            for (int dz = -28; dz <= 28; dz += 2) {
                int x = center.getX() + dx, z = center.getZ() + dz;
                // een golfkam om de 14 blokken, licht gebogen, die vooruit schuift
                if (Math.floorMod(x + (int) (Math.sin(z / 6.0) * 3) - (int) (time / 3), 14) != 0) continue;
                int y = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
                if (!mc.level.getBlockState(new BlockPos(x, y - 1, z)).is(Blocks.WATER)) continue;
                double height = 0.4 + 0.4 * Math.sin(z / 4.0 + time / 15.0);
                double px = x + mc.level.random.nextDouble(), pz = z + mc.level.random.nextDouble() * 2;
                mc.level.addParticle(ParticleTypes.CLOUD, px, y + height * 0.5, pz, 0.08, 0.01, 0);
                mc.level.addParticle(ParticleTypes.SPLASH, px, y + height, pz, 0.2, 0.1, 0);
            }
        }
    }

    private static boolean stormAtSea(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && mc.level.isThundering() && mc.level.getBiome(pos).is(BiomeTags.IS_OCEAN);
    }
}
