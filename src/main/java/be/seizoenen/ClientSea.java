package be.seizoenen;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.vehicle.Boat;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Golven en mist: een boot die je zelf bestuurt wordt op je eigen computer bewogen. */
public class ClientSea {
    static void init() {
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null || mc.isPaused()) return;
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

    private static boolean stormAtSea(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && mc.level.isThundering() && mc.level.getBiome(pos).is(BiomeTags.IS_OCEAN);
    }
}
