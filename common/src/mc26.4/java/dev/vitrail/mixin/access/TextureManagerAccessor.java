package dev.vitrail.mixin.access;

import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

/**
 * Opens the game's own register of loaded textures, so that an image bound to a sampler can be
 * named rather than described.
 * <p>
 * <strong>The label a texture carries is not an answer here.</strong> A texture loaded from a
 * resource is created with its identifier as its label, but the backend keeps it only while
 * validation layers are on, and this engine runs against a device that has them off. Reading the
 * label would print nothing at all and read as an image with no name.
 * <p>
 * This register is the other end of the same fact and holds under any device: the views it hands
 * a draw are the views held here. On this game a map entry is the manager's own entry type, which
 * holds the provider the texture came from and the handle it loaded, and no name reaches that
 * type; {@code dev.vitrail.mixin.game.EntryAccessor} lands inside it and answers both, and this map is walked with it.
 */
@Mixin(TextureManager.class)
public interface TextureManagerAccessor {

	@Accessor("byPath")
	Map<Identifier, Object> vitrail$byPath();
}
