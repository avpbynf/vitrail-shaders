package dev.vitrail.mixin;

import dev.vitrail.render.EntityIdentifiers;
import dev.vitrail.render.PackNameIds;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Says, for the length of the trim submission alone, which trim material is being drawn on worn
 * armour so a pack can tell trim vertices apart from the armour underneath.
 * <p>
 * <strong>Around the trim's own {@code submitModel} and nothing wider</strong>, which is the window
 * Iris uses ({@code mixin/entity_render_context/MixinEquipmentLayerRenderer.java},
 * {@code changeTrimTemp} and {@code changeTrimTemp2}). {@code ModelSubmitMixin} packs
 * {@link EntityIdentifiers} at construction of each submission, so wrapping that one call hands the
 * trim's vertices the pack's {@code item.properties} number for {@code minecraft:trim_<material>}
 * while restoring whatever item identifier stood before it immediately afterwards, even if the call
 * throws.
 * <p>
 * <strong>The 26.2 half.</strong> On 26.2 {@code renderLayers} submits armour layers (ordinal 0),
 * armour glint (ordinal 1) and the trim (ordinal 2), and the base material name comes off
 * {@code TrimMaterial.assets().base().suffix()}.
 */
@Mixin(EquipmentLayerRenderer.class)
public abstract class EquipmentLayerRendererMixin {

	@WrapOperation(
			method = "renderLayers("
					+ "Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;"
					+ "Lnet/minecraft/resources/ResourceKey;"
					+ "Lnet/minecraft/client/model/Model;"
					+ "Ljava/lang/Object;"
					+ "Lnet/minecraft/world/item/ItemStack;"
					+ "Lcom/mojang/blaze3d/vertex/PoseStack;"
					+ "Lnet/minecraft/client/renderer/SubmitNodeCollector;"
					+ "I"
					+ "Lnet/minecraft/resources/Identifier;"
					+ "II)V",
			at = @At(value = "INVOKE", ordinal = 2,
					target = "Lnet/minecraft/client/renderer/OrderedSubmitNodeCollector;"
							+ "submitModel("
							+ "Lnet/minecraft/client/model/Model;"
							+ "Ljava/lang/Object;"
							+ "Lcom/mojang/blaze3d/vertex/PoseStack;"
							+ "Lnet/minecraft/client/renderer/rendertype/RenderType;"
							+ "III"
							+ "Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;"
							+ "I"
							+ "Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;"
							+ ")V"),
			require = 1)
	private <S> void vitrail$trimItemId(OrderedSubmitNodeCollector collector,
			Model<? super S> model, S state, PoseStack poseStack, RenderType renderType,
			int lightCoords, int overlayCoords, int tintedColor,
			@Nullable TextureAtlasSprite sprite, int outlineColor,
			ModelFeatureRenderer.@Nullable CrumblingOverlay crumblingOverlay,
			Operation<Void> original, @Local ArmorTrim trim) {
		int previous = EntityIdentifiers.item();
		EntityIdentifiers.item(PackNameIds.trim(trim.material().value().assets().base().suffix()));
		try {
			original.call(collector, model, state, poseStack, renderType, lightCoords,
					overlayCoords, tintedColor, sprite, outlineColor, crumblingOverlay);
		} finally {
			EntityIdentifiers.item(previous);
		}
	}
}
