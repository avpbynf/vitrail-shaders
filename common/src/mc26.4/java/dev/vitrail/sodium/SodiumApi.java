package dev.vitrail.sodium;

import dev.vitrail.Vitrail;
import dev.vitrail.pack.program.TerrainPass;
import dev.vitrail.render.GeometryHold;
import dev.vitrail.render.TerrainDraw;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.commands.RenderPassDescriptor;
import com.mojang.renderpearl.api.textures.GpuSampler;
import net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.ChunkRenderMatrices;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.chunk.ChunkSectionLayerGroup;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

/**
 * The calls into Sodium that its builds for the three games spell differently, one method each,
 * so the code making them is shared and the difference lives in one file per game.
 * <p>
 * <strong>This is the 26.4 half</strong>, against Sodium 0.9.4 for that game, which follows the
 * game in handing the render pass to its caller rather than opening it itself.
 */
public final class SodiumApi {

        /** Whether the refusal below has been said, so that it is said once a session. */
        private static boolean refusalSaid;

        /** The chunk pass the renderer is drawing, written at the head of its {@code render}. */
        private static TerrainRenderPass chunkPass;

        /** The order independent stage that pass is being drawn in, or null on the classic road. */
        private static OitStage chunkStage;

        private SodiumApi() {
        }

        /**
         * Draws one group of chunk layers for the light's walk, inside {@code TerrainDraw.shadowPass}.
         * <p>
         * <strong>The pass is ours to open here.</strong> On 26.2 Sodium opened one per terrain pass of
         * the group and the chunk renderer mixin handed back, while that flag stood, the descriptor
         * {@link TerrainDraw#descriptor} names for it, which is the shadow map. {@code drawChunkLayer}
         * takes the pass on the two games after it, so this opens that same descriptor itself, through
         * {@link GeometryHold} as the mixin did, and draws the group into it with no order independent
         * stage, which is the classic path the game's own chunk sections take. The call hands it neither
         * the atlas sampler nor a stage: 26.4's {@code drawChunkLayer} takes no sampler at all and
         * stands a boolean where the stage stood, so the sampler this method is handed serves the two
         * older halves and goes unused here.
         * <p>
         * <strong>One pass handed in for the whole group, and one per terrain pass where they
         * differ.</strong> The opaque group is the solid and the cutout passes, and the descriptor is
         * asked here for the first of them. The chunk renderer mixin asks it again for each terrain pass
         * as the renderer reaches it, through {@link GeometryHold}, which joins this pass wherever the
         * two name the same attachments and opens another where a pack gave its shadow programs different
         * draw buffers: the pass per terrain pass of 26.2, answered the same way.
         * <p>
         * <strong>The draw commands are picked first.</strong> Sodium fills its batches in
         * {@code prepareChunkRendering} on this game, for every terrain pass at once, where the build
         * for 26.2 filled them inside the draw. The level calls it for the camera and nothing calls it for the light, and
         * the light's walk draws out of batches of its own, which only a fill made under the flag reaches,
         * so this makes that fill, with the light's lists standing and the face culling the chunk
         * renderer mixin turns off for it. Made outside the pass, since a fill may grow the shared index
         * buffer, and once for each group, since either group may be left out of the map: the second call
         * copies the same commands again and fills nothing twice.
         * <p>
         * <strong>No descriptor, no draw.</strong> 26.2 fell back on Sodium's own pass on the game's
         * target there, which the shadow stage guards against before it opens; drawn here, that would be
         * the world seen from the light painted over the picture, so this draws nothing and says so once.
         * <p>
         * <strong>26.4's {@code drawChunkLayer} is not 26.3's.</strong> The two arguments the call below
         * fills with a null and a false are the two the older call did not: no atlas sampler, and a
         * boolean standing where the order independent stage stood. Neither is this engine's to answer,
         * so neither is handed one.
         */
        public static void drawShadowLayer(SodiumWorldRenderer renderer, ChunkSectionLayerGroup group,
                        ChunkRenderMatrices matrices, Vec3 camera, GpuSampler sampler) {
                RenderTarget main = Minecraft.getInstance().gameRenderer.mainRenderTarget();
                TerrainPass first = group == ChunkSectionLayerGroup.TRANSLUCENT
                                ? TerrainPass.TRANSLUCENT
                                : TerrainPass.SOLID;
                RenderPassDescriptor descriptor = TerrainDraw.descriptor(first, main.getColorTextureView(),
                                main.getDepthTextureView());
                if (descriptor == null) {
                        if (!refusalSaid) {
                                refusalSaid = true;
                                Vitrail.logger().warn("Vitrail drew no {} terrain into the shadow map because the pack "
                                                + "names no pass for it, and on Minecraft 26.4 the only other pass is the game's "
                                                + "own picture", group);
                        }

                        return;
                }

                renderer.prepareChunkRendering(matrices, camera.x, camera.y, camera.z);
                try (RenderPass pass = GeometryHold.open(RenderSystem.getDevice().createCommandEncoder(),
                                descriptor)) {
                        renderer.drawChunkLayer(pass, group, matrices, camera.x, camera.y, camera.z, null,
                                        false);
                }
        }

        /**
         * Records the pass and the stage of the chunk draw about to be made, at the head of the renderer's
         * {@code render}.
         * <p>
         * <strong>Why a holder, and why written there.</strong> From Sodium 0.9.3-beta.2 the pass and the
         * stage no longer arrive as arguments of {@code begin} and {@code compileProgram} alone:
         * {@code begin} narrowed to the two and {@code compileProgram} grew a compilation parameter, so
         * no one handler over either method's arguments serves both that release and 0.9.2. The head of
         * {@code render} is the one point handed the pass, the stage and the atlas sampler on both, and
         * {@code begin} is called from it and nothing else, so what is written here is current wherever
         * {@code compileProgram} runs, and the handler there captures no argument and reads this
         * instead.
         * <p>
         * <strong>Stale values are read never.</strong> The holder is only read inside a chunk draw, and
         * every chunk draw writes it first: {@code compileProgram} is called by {@code begin} alone, and
         * {@code begin} by {@code render}, whose head has already written the pair being drawn. A pass
         * that draws nothing returns before {@code begin} and reads nothing.
         */
        public static void chunk(TerrainRenderPass pass, @Nullable OitStage stage) {
                chunkPass = pass;
                chunkStage = stage;
        }

        /** The chunk pass being drawn, or null where none was recorded. */
        public static TerrainRenderPass chunkPass() {
                return chunkPass;
        }

        /** The order independent stage it is being drawn in, or null on the classic road. */
        public static OitStage chunkStage() {
                return chunkStage;
        }
}
