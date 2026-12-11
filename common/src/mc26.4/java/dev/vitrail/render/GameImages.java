package dev.vitrail.render;

import dev.vitrail.mixin.access.TextureManagerAccessor;
import dev.vitrail.mixin.game.EntryAccessor;

import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;

import org.jspecify.annotations.Nullable;

import java.util.Map;

/**
 * Names the image a draw really binds, by asking the game which of its own textures that view
 * belongs to, and hands out the one the game holds under a name, for a pack that binds it live.
 * <p>
 * <strong>This exists because reading the wiring is not the same as reading the picture.</strong>
 * The road from a render type to a sampler is four handovers long - the type names an identifier,
 * the game resolves it to a view at prepare time, {@code EntityDraw} takes the view named
 * {@code Sampler0} out of the prepared type, and {@link GeometryProgram} binds it wherever the pack
 * asked for the atlas - and every one of them reads right while the screen says otherwise. A line
 * that names an image closes that gap with an observation instead of a fifth reading.
 * <p>
 * Answered once per program at its first draw and never per draw: the map is the game's own and
 * holds every texture it has loaded, so a lookup walks it whole.
 * <p>
 * On this game the map's values are the manager's own entry objects rather than the textures,
 * and {@link EntryAccessor} reaches the handle each entry holds; the view the game hands a draw
 * is the view that handle carries.
 */
final class GameImages {

	private GameImages() {
	}

	/**
	 * What to call the image behind a view, which is its identifier wherever the game holds one.
	 *
	 * @param view the image bound, or null where the pass has none of its own
	 */
	static String name(GpuTextureView view) {
		if (view == null) {
			return "one white pixel, this pass having no image of its own";
		}

		String size = view.getWidth(0) + "x" + view.getHeight(0);
		Minecraft minecraft = Minecraft.getInstance();
		TextureManager manager = minecraft == null ? null : minecraft.getTextureManager();
		if (manager == null) {
			return "an unnamed " + size + " image";
		}

		Map<Identifier, Object> loaded = ((TextureManagerAccessor) manager).vitrail$byPath();
		for (Map.Entry<Identifier, Object> entry : loaded.entrySet()) {
			TextureHandle handle = handleOf(entry.getValue());
			if (handle != null && view.equals(handle.textureView())) {
				return entry.getKey() + ", " + size;
			}
		}

		// Every image of the pack's own is one of these, the colour targets first of all, so this is
		// the ordinary answer for a sampler the chain fills rather than a fault.
		return "an image the game does not hold, " + size;
	}

	/**
	 * The view of the texture the game holds under that name, or of its missing texture where it
	 * holds none, for a pack texture bound live ({@code PackImages.Image.live}); null only where
	 * there is no client or the name is none.
	 * <p>
	 * Asked at every bind rather than kept, which is what Iris does
	 * ({@code pipeline/CustomTextureManager.java:156}) and what an atlas needs: a resource reload
	 * stitches it again into a texture of its own, and a view kept across that would be one the
	 * game has closed. Looked up in the map rather than through {@code TextureManager.getTexture},
	 * which registers and loads a texture it does not hold yet, so a name nothing answers would
	 * leave a texture of the game behind it for the rest of the session.
	 */
	static GpuTextureView held(Identifier location) {
		Minecraft minecraft = Minecraft.getInstance();
		TextureManager manager = minecraft == null ? null : minecraft.getTextureManager();
		if (manager == null || location == null) {
			return null;
		}

		Map<Identifier, Object> loaded = ((TextureManagerAccessor) manager).vitrail$byPath();
		TextureHandle handle = handleOf(loaded.get(location));
		if (handle != null && handle.textureView() != null) {
			return handle.textureView();
		}

		TextureHandle missing = handleOf(loaded.get(MissingTextureAtlasSprite.getLocation()));

		return missing == null ? null : missing.textureView();
	}

	/**
	 * The handle a map entry is holding, or null where it holds none yet: an entry the manager
	 * makes for a texture it has not loaded holds nothing until the load applies one.
	 */
	private static @Nullable TextureHandle handleOf(@Nullable Object entry) {
		return entry == null ? null : ((EntryAccessor) entry).vitrail$current();
	}
}
