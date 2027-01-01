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
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.UvMapping;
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
 * while restoring whatever item identifier stood before it immediately afterwards, before the
 * trimmed armour glint submission and even if the call throws.
 * <p>
 * <strong>The 26.3 half.</strong> On 26.3 {@code renderLayers} submits armour layers (ordinal 0),
 * the trim (ordinal 1) and the trimmed armour glint (ordinal 2), and the base material name is the
 * last path segment of {@code TrimMaterial.paletteId()} (for example {@code trim/gold} to
 * {@code gold}).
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
			at = @At(value = "INVOKE", ordinal = 1,
					target = "Lnet/minecraft/client/renderer/OrderedSubmitNodeCollector;"
							+ "submitModel("
							+ "Lnet/minecraft/client/model/Model;"
							+ "Ljava/lang/Object;"
							+ "Lcom/mojang/blaze3d/vertex/PoseStack;"
							+ "Lnet/minecraft/client/renderer/rendertype/RenderType;"
							+ "III"
							+ "Lnet/minecraft/client/renderer/texture/UvMapping;"
							+ "I)V"),
			require = 1)
	private <S> void vitrail$trimItemId(OrderedSubmitNodeCollector collector,
			Model<? super S> model, S state, PoseStack poseStack, RenderType renderType,
			int lightCoords, int overlayCoords, int tintedColor, @Nullable UvMapping uvMapping,
			int outlineColor, Operation<Void> original, @Local ArmorTrim trim) {
		int previous = EntityIdentifiers.item();
		EntityIdentifiers.item(PackNameIds.trim(trim.material().value().paletteId().getPath()));
		try {
			original.call(collector, model, state, poseStack, renderType, lightCoords,
					overlayCoords, tintedColor, uvMapping, outlineColor);
		} finally {
			EntityIdentifiers.item(previous);
		}
	}
}
