package dev.vitrail.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.world.level.Level;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Answers the camera's partial tick with a number rather than a crash while the camera has no level
 * behind it, which is the state a level that failed to finish loading leaves behind.
 * <p>
 * <strong>The crash this guards is real and reported, and the shape of it is worth writing
 * down.</strong> The game's own frame extraction asks the camera for the partial tick of the entity
 * it rides whenever a level stands ({@code GameRenderer.extract}: {@code shouldRenderLevel} is the
 * guard, and it is the MINECRAFT's level it asks of). The camera's own level, though, is set on a
 * different road: it is given to the camera by the walk that loads the level, and when anything on
 * that road throws - a renderer class that failed to load under a mixin that no longer applies,
 * which is exactly what a newer Sodium than this engine was built beside does to the chunk
 * renderer - the game catches the exception and carries on, the level is there and the camera never
 * learned of it, and the next frame answers {@code this.level.tickRateManager()} on a null level:
 * {@code NullPointerException} at {@code Camera.getCameraEntityPartialTicks}, and that one line is
 * all the crash report says. Whatever broke is sitting somewhere else entirely, usually wrapped in
 * a caught error one screen of log above, and nothing about the report points at it.
 * <p>
 * <strong>The answer here is the second branch's own number, and not the frozen branch's.</strong>
 * The method's whole body is one ternary: frozen answers {@code 1.0F}, anything else answers the
 * tracker's own game-time partial tick. A camera with no level cannot ask whether its entity is
 * frozen, so the frozen branch is the one that cannot be answered, and the tracker's is the
 * remaining answer and the honest one: the game reads this value for the hurt bob and the death
 * fall of the camera entity's state, and a number off by a frame on a loading screen is beneath
 * notice where a crash is not.
 * <p>
 * A guard and not a fix: whatever threw on the loading road is still thrown, still logged where it
 * was, and still worth finding - on the Sodium mismatch that motivated this, the mixins on the
 * chunk renderer are written against the shapes every build of that line shares, so the class loads
 * again and the loading road finishes. What this changes is the aftermath of any failure like it:
 * the frame draws what there is to draw, the loading screen stays up, and the crash that said
 * nothing now says nothing and costs nothing either.
 * <p>
 * <strong>Both games carry the method with the same name and the same argument</strong>, which is
 * why this is in the shared set: the hand's own rendering asks it on either side
 * ({@code HandDraw} calls it straight), and the two engines only disagree about who calls it
 * during extraction. {@code require = 1} because a silent guard is a crash that came back.
 */
@Mixin(Camera.class)
public abstract class CameraMixin {

	@Shadow
	private @Nullable Level level;

	@Inject(method = "getCameraEntityPartialTicks", at = @At("HEAD"), cancellable = true, require = 1)
	private void vitrail$noLevel(DeltaTracker deltaTracker, CallbackInfoReturnable<Float> callback) {
		if (this.level == null) {
			callback.setReturnValue(deltaTracker.getGameTimeDeltaPartialTick(true));
		}
	}
}
