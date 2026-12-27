package be.seizoenen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Tekent bewegende golven boven de zee tijdens een storm. */
public class ClientWaves {
    private static final int RADIUS = 32;

    static void init() {
        NeoForge.EVENT_BUS.addListener(ClientWaves::render);
    }

    private static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || !mc.level.isThundering()
                || !mc.level.getBiome(mc.player.blockPosition()).is(BiomeTags.IS_OCEAN)) return;

        Vec3 cam = event.getCamera().getPosition();
        BlockPos center = mc.player.blockPosition();
        int sea = mc.level.getSeaLevel();
        float time = mc.level.getGameTime() % 100000 + event.getPartialTick().getGameTimeDeltaPartialTick(false);
        TextureAtlasSprite water = mc.getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
                .apply(ResourceLocation.withDefaultNamespace("block/water_still"));

        BufferBuilder buffer = Tesselator.getInstance()
                .begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = center.getX() - RADIUS; x < center.getX() + RADIUS; x++) {
            for (int z = center.getZ() - RADIUS; z < center.getZ() + RADIUS; z++) {
                // enkel op open water
                if (!mc.level.getBlockState(pos.set(x, sea - 1, z)).is(Blocks.WATER)
                        || !mc.level.getBlockState(pos.set(x, sea, z)).isAir()) continue;
                int[][] corners = {{x, z}, {x, z + 1}, {x + 1, z + 1}, {x + 1, z}};
                for (int i = 0; i < 4; i++) {
                    int cx = corners[i][0], cz = corners[i][1];
                    float h = height(cx, cz, time, center);
                    float foam = Math.max(0, h - 0.8f);   // witte koppen
                    buffer.addVertex((float) (cx - cam.x), (float) (sea - 0.1 + h - cam.y), (float) (cz - cam.z))
                            .setUv(i < 2 ? water.getU0() : water.getU1(),
                                    i == 0 || i == 3 ? water.getV0() : water.getV1())
                            .setColor(Math.min(1, 0.15f + foam + h * 0.1f), Math.min(1, 0.3f + foam + h * 0.15f),
                                    Math.min(1, 0.55f + foam + h * 0.15f), 0.85f);
                }
            }
        }
        MeshData mesh = buffer.build();
        if (mesh == null) return;

        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_BLOCKS);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.disableCull();
        BufferUploader.drawWithShader(mesh);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    /** Hoogte van de golf; aan de rand van het gebied loopt ze uit tot vlak. */
    private static float height(int x, int z, float time, BlockPos center) {
        double big = Math.sin(x * 0.35 + Math.sin(z * 0.12) * 2 - time * 0.11);
        double small = Math.sin((x + z) * 0.8 - time * 0.2);
        double edge = Math.max(Math.abs(x - center.getX()), Math.abs(z - center.getZ()));
        double fade = Math.clamp((RADIUS - edge) / 8.0, 0, 1);
        return (float) (((big + 1) * 0.65 + (small + 1) * 0.12) * fade);
    }
}
