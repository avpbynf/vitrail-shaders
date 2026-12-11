package dev.vitrail.mixin.game;

import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureProvider;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * The handle and the provider an entry of the texture manager's map is holding, which this game
 * tucks inside a private entry type no name reaches. The accessor lands inside that type through
 * the string name below, and every reader of the map casts to this to reach what the entry holds.
 * <p>
 * The field types erase onto the two interfaces exactly - the handle's type variable extends
 * {@link TextureHandle} and the provider's extends {@link TextureProvider} - so the generated
 * getters match the fields' own descriptors.
 */
@Mixin(targets = "net.minecraft.client.renderer.texture.TextureManager$Entry")
public interface EntryAccessor {

	@Accessor("current")
	TextureHandle vitrail$current();

	@Accessor("provider")
	TextureProvider<?, ?> vitrail$provider();
}
