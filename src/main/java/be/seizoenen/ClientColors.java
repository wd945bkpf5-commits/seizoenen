package be.seizoenen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.util.FastColor;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Gras en bladeren veranderen van kleur met het seizoen. */
public class ClientColors {
    private static Season shown;

    static void init(IEventBus modBus) {
        ClientSea.init();
        modBus.addListener((RegisterColorHandlersEvent.Block e) -> {
            e.register((state, getter, pos, index) -> tint(getter == null || pos == null
                            ? GrassColor.getDefaultColor() : BiomeColors.getAverageGrassColor(getter, pos)),
                    Blocks.GRASS_BLOCK, Blocks.SHORT_GRASS, Blocks.TALL_GRASS, Blocks.FERN, Blocks.LARGE_FERN);
            e.register((state, getter, pos, index) -> tint(getter == null || pos == null
                            ? FoliageColor.getDefaultColor() : BiomeColors.getAverageFoliageColor(getter, pos)),
                    Blocks.OAK_LEAVES, Blocks.DARK_OAK_LEAVES, Blocks.ACACIA_LEAVES,
                    Blocks.JUNGLE_LEAVES, Blocks.MANGROVE_LEAVES, Blocks.VINE);
        });
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) { shown = null; return; }
            Season now = Season.of(mc.level);
            if (now != shown) {
                shown = now;
                mc.levelRenderer.allChanged();   // chunks opnieuw tekenen
            }
        });
    }

    private static int tint(int base) {
        Season s = shown == null ? Season.LENTE : shown;
        return FastColor.ARGB32.lerp(s == Season.ZOMER ? 0.25f : 0.6f, 0xFF000000 | base, 0xFF000000 | s.color);
    }
}
