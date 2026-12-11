package dev.vitrail.mixin.game;

import com.mojang.blaze3d.pipeline.PipelineCache;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

/**
 * The map behind one of the game's pipeline caches, which 26.3 keeps per resource load where 26.2
 * kept one on the device. {@code GraphicsApi.dropEntityPipelines} takes the entity pipelines out of
 * it when the entity mesh's answer moves, as the 26.2 device mixin took them out of the device's.
 * <p>
 * This game keys the map by the pipeline and the subpass together, in {@code PipelineCache.Key},
 * so the answer takes the key's own pipeline out rather than the map's own key.
 */
@Mixin(PipelineCache.class)
public interface PipelineCacheAccessor {

	@Accessor("cache")
	Map<PipelineCache.Key, CompiledRenderPipeline> vitrail$cache();
}
