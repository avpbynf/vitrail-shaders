package dev.vitrail.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Answers the partial tick of the camera's entity on a camera that stands in no level yet, rather
 * than crashing the frame that asks for it.
 * <p>
 * <strong>Why a camera can be asked while its level is null.</strong> The method reads the level's
 * tick rate manager before anything else, so the question only stands to crash where the camera
 * has been built and the level not yet assigned to it. The frame that joins a world is that frame:
 * the game hands the level over in one run, and when anything in that run throws on the way - a
 * renderer that a mod built against another release of another mod refused to apply - the run
 * stops with the level reached and the camera not, and every frame after it crashes in the game's
 * own extraction rather than in whatever stopped the handover. Answering here takes the crash out
 * of that path, whatever else went wrong first, and the shadow stage's own camera is covered by the
 * same line should it ever stand in no level.
 * <p>
 * <strong>The answer is the one the method gives for an entity that is not frozen.</strong> The
 * whole of it is {@code level.tickRateManager().isEntityFrozen(entity) ? 1.0f :
 * delta.getGameTimeDeltaPartialTick(true)}: with no level there is no rate manager to ask, and the
 * unfrozen arm is the answer every camera but a frozen one carries, so the state this reads in no
 * level's absence is the one the frame would have had for nearly every camera anyway. The frozen
 * arm is unreachable rather than guessed at: a frozen camera entity needs the level that froze it.
 */
@Mixin(Camera.class)
public abstract class CameraMixin {

        @Shadow
        private Level level;

        @Inject(method = "getCameraEntityPartialTicks", at = @At("HEAD"), cancellable = true, require = 1)
        private void vitrail$standsInNoLevel(DeltaTracker delta,
                        CallbackInfoReturnable<Float> callback) {
                if (this.level == null) {
                        callback.setReturnValue(delta.getGameTimeDeltaPartialTick(true));
                }
        }
}
