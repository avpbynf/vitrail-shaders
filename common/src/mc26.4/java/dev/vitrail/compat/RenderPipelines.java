package dev.vitrail.compat;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.variant.BlockRenderPipelineVariant;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.minecraft.client.renderer.pipeline.variant.GuiRenderPipelineVariant;
import net.minecraft.client.renderer.pipeline.variant.ItemRenderPipelineVariant;
import net.minecraft.client.renderer.pipeline.variant.LineRenderPipelineVariant;
import net.minecraft.client.renderer.pipeline.variant.ParticleRenderPipelineVariant;
import net.minecraft.client.renderer.pipeline.variant.TextRenderPipelineVariant;
import net.minecraft.client.renderer.SkyRenderer.SkyElement;

import org.jspecify.annotations.Nullable;

/**
 * The game's own pipeline catalogue under the names Minecraft 26.2 and 26.3 knew it by, which
 * Minecraft 26.4 no longer answers to: the fixed table of constants became a table of families
 * ({@code RenderPipelines.terrain}, {@code .block}, {@code .entity}, {@code .item}, {@code .text},
 * {@code .gui}, {@code .lines}, {@code .particle}, {@code .sky}, {@code .clouds}, and a few one-off
 * cases) that build a pipeline from a parameters record and cache it on the parameters, so the
 * shared sources are rewritten onto this class by {@code versions/26.4.remap} and keep naming a
 * draw by the field they always named.
 * <p>
 * <strong>Every field holds the instance the game itself draws with, and that is the whole
 * point.</strong> The families cache on the parameters record's equality
 * ({@code RenderPipelines.dynamicPipeline}), so this class's {@code block(new BlockParameters(SOLID,
 * null))} and the game's own {@code RenderTypes.solid()} answer the same cached instance, and the
 * tables keyed on reference identity still key on the pipeline the game is drawing. Each field
 * below names the render type that hands the game the same instance, the way the game's own
 * {@code RenderTypes.java} builds it.
 * <p>
 * <strong>The {@code null} stage is the one without order-independent transparency.</strong> Where
 * the game builds a family through a stage function ({@code stage -> entity(new EntityParameters(
 * TRANSLUCENT, stage))}) it draws the staged pipeline while improved transparency is on, and the
 * plain one this class holds while it is off; the staged instances this class does not hold are
 * left unkeyed and the engine's log names what it saw. The shadow, the crumbling overlay and the
 * weather took the stage directly even on this game, and their fields hold the {@code null} stage
 * of each.
 */
public final class RenderPipelines {

	/** The enchantment glint, still a fixed constant on 26.4. */
	public static final RenderPipeline GLINT = net.minecraft.client.renderer.pipeline.RenderPipelines.GLINT;

	/** {@code RenderTypes.solid}: the opaque terrain. */
	public static final RenderPipeline SOLID_BLOCK = net.minecraft.client.renderer.pipeline.RenderPipelines
			.block(new net.minecraft.client.renderer.pipeline.RenderPipelines.BlockParameters(
					BlockRenderPipelineVariant.SOLID, null));

	/** {@code RenderTypes.cutout}: the cutout terrain. */
	public static final RenderPipeline CUTOUT_BLOCK = net.minecraft.client.renderer.pipeline.RenderPipelines
			.block(new net.minecraft.client.renderer.pipeline.RenderPipelines.BlockParameters(
					BlockRenderPipelineVariant.CUTOUT, null));

	/** {@code RenderTypes.translucent}: the translucent terrain, without improved transparency. */
	public static final RenderPipeline TRANSLUCENT_BLOCK = net.minecraft.client.renderer.pipeline.RenderPipelines
			.block(new net.minecraft.client.renderer.pipeline.RenderPipelines.BlockParameters(
					BlockRenderPipelineVariant.TRANSLUCENT, null));

	/** {@code RenderTypes.entitySolid}: the opaque entities. */
	public static final RenderPipeline ENTITY_SOLID = net.minecraft.client.renderer.pipeline.RenderPipelines
			.entity(new net.minecraft.client.renderer.pipeline.RenderPipelines.EntityParameters(
					EntityRenderPipelineVariant.SOLID, null));

	/**
	 * {@code RenderTypes.entitySolidZOffsetForward}: the opaque entities pushed toward the eye.
	 * The layering that pushed them left the pipeline and became a property of the render type, so
	 * this is the entity pipeline itself and {@link #ENTITY_SOLID} the same instance.
	 */
	public static final RenderPipeline ENTITY_SOLID_Z_OFFSET_FORWARD =
			net.minecraft.client.renderer.pipeline.RenderPipelines
					.entity(new net.minecraft.client.renderer.pipeline.RenderPipelines.EntityParameters(
							EntityRenderPipelineVariant.SOLID, null));

	/** {@code RenderTypes.entityCutout}: the cutout entities. */
	public static final RenderPipeline ENTITY_CUTOUT = net.minecraft.client.renderer.pipeline.RenderPipelines
			.entity(new net.minecraft.client.renderer.pipeline.RenderPipelines.EntityParameters(
					EntityRenderPipelineVariant.CUTOUT, null));

	/**
	 * {@code RenderTypes.entityCutoutZOffset}: the cutout entities pushed toward the eye, which is
	 * the cutout entity pipeline itself for the same reason as the solid one above.
	 */
	public static final RenderPipeline ENTITY_CUTOUT_Z_OFFSET =
			net.minecraft.client.renderer.pipeline.RenderPipelines
					.entity(new net.minecraft.client.renderer.pipeline.RenderPipelines.EntityParameters(
							EntityRenderPipelineVariant.CUTOUT, null));

	/** {@code RenderTypes.entityCutoutCull}: the cutout entities the back face is culled on. */
	public static final RenderPipeline ENTITY_CUTOUT_CULL = net.minecraft.client.renderer.pipeline.RenderPipelines
			.entity(new net.minecraft.client.renderer.pipeline.RenderPipelines.EntityParameters(
					EntityRenderPipelineVariant.CUTOUT_CULL, null));

	/** {@code RenderTypes.entityCutoutDissolve}: the entities that dissolve onto a mask. */
	public static final RenderPipeline ENTITY_CUTOUT_DISSOLVE =
			net.minecraft.client.renderer.pipeline.RenderPipelines
					.entity(new net.minecraft.client.renderer.pipeline.RenderPipelines.EntityParameters(
							EntityRenderPipelineVariant.CUTOUT_DISSOLVE, null));

	/** {@code RenderTypes.armorCutoutNoCull}: the armour over a mob. */
	public static final RenderPipeline ARMOR_CUTOUT_NO_CULL =
			net.minecraft.client.renderer.pipeline.RenderPipelines
					.entity(new net.minecraft.client.renderer.pipeline.RenderPipelines.EntityParameters(
							EntityRenderPipelineVariant.ARMOR_CUTOUT_NO_CULL, null));

	/** {@code RenderTypes.armorCutoutNoCullGlint}: the glint over the armour. */
	public static final RenderPipeline ARMOR_CUTOUT_NO_CULL_GLINT =
			net.minecraft.client.renderer.pipeline.RenderPipelines
					.entity(new net.minecraft.client.renderer.pipeline.RenderPipelines.EntityParameters(
							EntityRenderPipelineVariant.ARMOR_CUTOUT_NO_CULL_GLINT, null));

	/** {@code RenderTypes.armorDecalCutoutNoCull}: the decal over the armour. */
	public static final RenderPipeline ARMOR_DECAL_CUTOUT_NO_CULL =
			net.minecraft.client.renderer.pipeline.RenderPipelines
					.entity(new net.minecraft.client.renderer.pipeline.RenderPipelines.EntityParameters(
							EntityRenderPipelineVariant.ARMOR_DECAL_CUTOUT_NO_CULL, null));

	/** {@code RenderTypes.wolfArmorCracks}: the cracks over a wolf's armour. */
	public static final RenderPipeline WOLF_ARMOR_CRACKS =
			net.minecraft.client.renderer.pipeline.RenderPipelines
					.entity(new net.minecraft.client.renderer.pipeline.RenderPipelines.EntityParameters(
							EntityRenderPipelineVariant.WOLF_ARMOR_CRACKS, null));

	/** {@code RenderTypes.bannerPattern}: a banner's printed pattern. */
	public static final RenderPipeline BANNER_PATTERN =
			net.minecraft.client.renderer.pipeline.RenderPipelines
					.entity(new net.minecraft.client.renderer.pipeline.RenderPipelines.EntityParameters(
							EntityRenderPipelineVariant.BANNER_PATTERN, null));

	/** {@code RenderTypes.endCrystalBeam}: an End crystal's beam. */
	public static final RenderPipeline END_CRYSTAL_BEAM =
			net.minecraft.client.renderer.pipeline.RenderPipelines
					.entity(new net.minecraft.client.renderer.pipeline.RenderPipelines.EntityParameters(
							EntityRenderPipelineVariant.END_CRYSTAL_BEAM, null));

	/** {@code RenderTypes.entityTranslucent}: the translucent entities, without improved transparency. */
	public static final RenderPipeline ENTITY_TRANSLUCENT =
			net.minecraft.client.renderer.pipeline.RenderPipelines
					.entity(new net.minecraft.client.renderer.pipeline.RenderPipelines.EntityParameters(
							EntityRenderPipelineVariant.TRANSLUCENT, null));

	/** {@code RenderTypes.entityTranslucentCull}: the culled translucent entities. */
	public static final RenderPipeline ENTITY_TRANSLUCENT_CULL =
			net.minecraft.client.renderer.pipeline.RenderPipelines
					.entity(new net.minecraft.client.renderer.pipeline.RenderPipelines.EntityParameters(
							EntityRenderPipelineVariant.TRANSLUCENT_CULL, null));

	/**
	 * {@code RenderTypes.entityTranslucentEmissive}: the emissive translucent entities, without
	 * improved transparency.
	 */
	public static final RenderPipeline ENTITY_TRANSLUCENT_EMISSIVE =
			net.minecraft.client.renderer.pipeline.RenderPipelines
					.entity(new net.minecraft.client.renderer.pipeline.RenderPipelines.EntityParameters(
							EntityRenderPipelineVariant.TRANSLUCENT_EMISSIVE, null));

	/** {@code RenderTypes.breezeWind}: the wind around a breeze. */
	public static final RenderPipeline BREEZE_WIND = net.minecraft.client.renderer.pipeline.RenderPipelines
			.entity(new net.minecraft.client.renderer.pipeline.RenderPipelines.EntityParameters(
					EntityRenderPipelineVariant.BREEZE_WIND, null));

	/** {@code RenderTypes.eyes}: the eyes that glow in the dark, without improved transparency. */
	public static final RenderPipeline EYES = net.minecraft.client.renderer.pipeline.RenderPipelines
			.entity(new net.minecraft.client.renderer.pipeline.RenderPipelines.EntityParameters(
					EntityRenderPipelineVariant.EYES, null));

	/** {@code RenderTypes.energySwirl}: the swirl over a charged creeper. */
	public static final RenderPipeline ENERGY_SWIRL = net.minecraft.client.renderer.pipeline.RenderPipelines
			.entity(new net.minecraft.client.renderer.pipeline.RenderPipelines.EntityParameters(
					EntityRenderPipelineVariant.ENERGY_SWIRL, null));

	/** {@code RenderTypes.entityShadow}: the blob under an entity, without improved transparency. */
	public static final RenderPipeline ENTITY_SHADOW =
			net.minecraft.client.renderer.pipeline.RenderPipelines.entityShadow(null);

	/** {@code RenderTypes.itemCutout}: the opaque cutout items. */
	public static final RenderPipeline ITEM_CUTOUT = net.minecraft.client.renderer.pipeline.RenderPipelines
			.item(new net.minecraft.client.renderer.pipeline.RenderPipelines.ItemParameters(
					ItemRenderPipelineVariant.CUTOUT, null));

	/** {@code RenderTypes.itemTranslucent}: the translucent items, without improved transparency. */
	public static final RenderPipeline ITEM_TRANSLUCENT = net.minecraft.client.renderer.pipeline.RenderPipelines
			.item(new net.minecraft.client.renderer.pipeline.RenderPipelines.ItemParameters(
					ItemRenderPipelineVariant.TRANSLUCENT, null));

	/** {@code RenderTypes.text}: the text in the world. */
	public static final RenderPipeline TEXT = net.minecraft.client.renderer.pipeline.RenderPipelines
			.text(new net.minecraft.client.renderer.pipeline.RenderPipelines.TextParameters(
					TextRenderPipelineVariant.WORLD, null));

	/** {@code RenderTypes.textSeeThrough}: the text read through the terrain. */
	public static final RenderPipeline TEXT_SEE_THROUGH = net.minecraft.client.renderer.pipeline.RenderPipelines
			.text(new net.minecraft.client.renderer.pipeline.RenderPipelines.TextParameters(
					TextRenderPipelineVariant.WORLD_SEE_THROUGH, null));

	/** {@code RenderTypes.textPolygonOffset}: the text pushed toward the eye. */
	public static final RenderPipeline TEXT_POLYGON_OFFSET =
			net.minecraft.client.renderer.pipeline.RenderPipelines
					.text(new net.minecraft.client.renderer.pipeline.RenderPipelines.TextParameters(
							TextRenderPipelineVariant.WORLD_POLYGON_OFFSET, null));

	/** {@code RenderTypes.textGrayscale}: the grayscale text in the world. */
	public static final RenderPipeline TEXT_GRAYSCALE = net.minecraft.client.renderer.pipeline.RenderPipelines
			.text(new net.minecraft.client.renderer.pipeline.RenderPipelines.TextParameters(
					TextRenderPipelineVariant.WORLD_GRAYSCALE, null));

	/** {@code RenderTypes.textGrayscaleSeeThrough}: the grayscale text read through the terrain. */
	public static final RenderPipeline TEXT_GRAYSCALE_SEE_THROUGH =
			net.minecraft.client.renderer.pipeline.RenderPipelines
					.text(new net.minecraft.client.renderer.pipeline.RenderPipelines.TextParameters(
							TextRenderPipelineVariant.WORLD_GRAYSCALE_SEE_THROUGH, null));

	/** {@code RenderTypes.textGrayscalePolygonOffset}: the grayscale text pushed toward the eye. */
	public static final RenderPipeline TEXT_GRAYSCALE_POLYGON_OFFSET =
			net.minecraft.client.renderer.pipeline.RenderPipelines
					.text(new net.minecraft.client.renderer.pipeline.RenderPipelines.TextParameters(
							TextRenderPipelineVariant.WORLD_GRAYSCALE_POLYGON_OFFSET, null));

	/**
	 * {@code RenderTypes.gui}: the GUI's flat colour. On this game the GUI's pipelines are a class
	 * of their own and the quads the shared screens draw name them by it, so the field carries that
	 * type rather than the pipeline one the rest of this table holds; the older two games named
	 * these two by the same field typed as a pipeline.
	 */
	public static final net.minecraft.client.gui.GuiPipeline GUI = net.minecraft.client.gui.GuiPipeline.DEFAULT;

	/** {@code RenderTypes.guiTextured}: the GUI's textured quads, of the GUI's own class here. */
	public static final net.minecraft.client.gui.GuiPipeline GUI_TEXTURED = net.minecraft.client.gui.GuiPipeline.TEXTURED;

	/** {@code RenderTypes.lines}: the block outline among the lines in the world. */
	public static final RenderPipeline LINES = net.minecraft.client.renderer.pipeline.RenderPipelines
			.lines(new net.minecraft.client.renderer.pipeline.RenderPipelines.LinesParameters(
					LineRenderPipelineVariant.SOLID, null));

	/** {@code RenderTypes.linesTranslucent}: the translucent lines. */
	public static final RenderPipeline LINES_TRANSLUCENT = net.minecraft.client.renderer.pipeline.RenderPipelines
			.lines(new net.minecraft.client.renderer.pipeline.RenderPipelines.LinesParameters(
					LineRenderPipelineVariant.TRANSLUCENT, null));

	/** {@code RenderTypes.linesDepthBias}: the outline over a block, drawn clear of its face. */
	public static final RenderPipeline SECONDARY_BLOCK_OUTLINE =
			net.minecraft.client.renderer.pipeline.RenderPipelines
					.lines(new net.minecraft.client.renderer.pipeline.RenderPipelines.LinesParameters(
							LineRenderPipelineVariant.SOLID_WITH_DEPTH_BIAS, null));

	/** {@code RenderTypes.particleOpaque}: the opaque particles. */
	public static final RenderPipeline OPAQUE_PARTICLE = net.minecraft.client.renderer.pipeline.RenderPipelines
			.particle(new net.minecraft.client.renderer.pipeline.RenderPipelines.ParticleParameters(
					ParticleRenderPipelineVariant.OPAQUE, null));

	/** {@code RenderTypes.particleTranslucent}: the translucent particles. */
	public static final RenderPipeline TRANSLUCENT_PARTICLE =
			net.minecraft.client.renderer.pipeline.RenderPipelines
					.particle(new net.minecraft.client.renderer.pipeline.RenderPipelines.ParticleParameters(
							ParticleRenderPipelineVariant.TRANSLUCENT, null));

	/**
	 * {@code RenderTypes.weather}: the rain and the snow, without improved transparency; the
	 * renderer hands the weather the stage it is drawing through, so the plain stage is the one
	 * this holds.
	 */
	public static final RenderPipeline WEATHER = net.minecraft.client.renderer.pipeline.RenderPipelines
			.particle(new net.minecraft.client.renderer.pipeline.RenderPipelines.ParticleParameters(
					ParticleRenderPipelineVariant.WEATHER, null));

	/** {@code RenderTypes.crumbling}: the overlay on a block being mined, without transparency. */
	public static final RenderPipeline CRUMBLING = net.minecraft.client.renderer.pipeline.RenderPipelines
			.crumbling(null);

	/** {@code CloudRenderer.render} on fancy clouds: the clouds in the sky. */
	public static final RenderPipeline CLOUDS = net.minecraft.client.renderer.pipeline.RenderPipelines
			.clouds(new net.minecraft.client.renderer.pipeline.RenderPipelines.CloudParameters(true));

	/** {@code SkyRenderer.renderEndSky}: the sky in the End. */
	public static final RenderPipeline END_SKY = net.minecraft.client.renderer.pipeline.RenderPipelines
			.sky(new net.minecraft.client.renderer.pipeline.RenderPipelines.SkyParameters(SkyElement.END_SKY));

	private RenderPipelines() {
	}

	/**
	 * Whether the game drew the pipeline with order-independent transparency on, which 26.4 asks
	 * per family through the stage the draw runs in. The shared tables hold the plain instances
	 * alone, so a question this answers {@code null} for is one the shared code does not ask yet.
	 *
	 * @return always {@code null}: no shared table keys a staged pipeline today
	 */
	public static @Nullable OitStage stageOf(RenderPipeline pipeline) {
		return null;
	}
}
