package net.hydra.jojomod.mixin.silver_chariot;

import com.mojang.blaze3d.Blaze3D;
import net.hydra.jojomod.client.SilverChariotClient;
import net.hydra.jojomod.event.powers.StandUser;
import net.hydra.jojomod.event.powers.whitesnake.disc.DiscItemData;
import net.hydra.jojomod.stand.powers.PowersSilverChariot;
import net.hydra.jojomod.stand.powers.PowersTowerOfGray;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.SmoothDouble;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MouseHandler.class, priority = 2000)
public abstract class SilverChariotMouseHandlerMixin {

    @Inject(method = "turnPlayer()V", at = @At("HEAD"), cancellable = true)
    private void roundabout$controlView(CallbackInfo ci) {
        Entity stand = roundabout$getControlledStand();
        if (stand != null) {
            ci.cancel();
            roundabout$turnControlledStand(stand);
            return;
        }
        if (minecraft.player != null && !DiscItemData.hasPlayerControl(minecraft.player)) {
            ci.cancel();
        }
    }

    @Unique
    private void roundabout$turnControlledStand(Entity stand) {
        double time = Blaze3D.getTime();
        double elapsed = time - lastMouseEventTime;
        lastMouseEventTime = time;
        if (!isMouseGrabbed() || !minecraft.isWindowActive()) {
            accumulatedDX = 0.0D;
            accumulatedDY = 0.0D;
            return;
        }

        double sensitivity = minecraft.options.sensitivity().get() * 0.6F + 0.2F;
        double sensitivityCubed = sensitivity * sensitivity * sensitivity;
        double sensitivityScale = sensitivityCubed * 8.0D;
        double yawDelta;
        double pitchDelta;
        if (minecraft.options.smoothCamera) {
            yawDelta = smoothTurnX.getNewDeltaValue(accumulatedDX * sensitivityScale, elapsed * sensitivityScale);
            pitchDelta = smoothTurnY.getNewDeltaValue(accumulatedDY * sensitivityScale, elapsed * sensitivityScale);
        } else if (minecraft.options.getCameraType().isFirstPerson() && minecraft.player.isScoping()) {
            smoothTurnX.reset();
            smoothTurnY.reset();
            yawDelta = accumulatedDX * sensitivityCubed;
            pitchDelta = accumulatedDY * sensitivityCubed;
        } else {
            smoothTurnX.reset();
            smoothTurnY.reset();
            yawDelta = accumulatedDX * sensitivityScale;
            pitchDelta = accumulatedDY * sensitivityScale;
        }

        accumulatedDX = 0.0D;
        accumulatedDY = 0.0D;
        if (minecraft.options.invertYMouse().get()) pitchDelta = -pitchDelta;
        minecraft.getTutorial().onMouse(yawDelta, pitchDelta);
        if (minecraft.player != null
                && ((StandUser) minecraft.player).roundabout$getStandPowers() instanceof PowersSilverChariot) {
            SilverChariotClient.turnCamera(stand, yawDelta, pitchDelta);
        } else {
            float yaw = stand.getYRot() + (float) (yawDelta * 0.15D);
            float pitch = Mth.clamp(stand.getXRot() + (float) (pitchDelta * 0.15D), -90.0F, 90.0F);
            stand.setYRot(yaw);
            stand.setXRot(pitch);
            stand.setYHeadRot(yaw);
            stand.yRotO = yaw;
            stand.xRotO = pitch;
        }
    }

    @Unique
    private Entity roundabout$getControlledStand() {
        LocalPlayer localPlayer = minecraft.player;
        if (localPlayer == null) {
            return null;
        }
        if (((StandUser) localPlayer).roundabout$getStandPowers() instanceof PowersSilverChariot powers
                && powers.isPiloting()) {
            return powers.getPilotingStand();
        }
        if (((StandUser) localPlayer).roundabout$getStandPowers() instanceof PowersTowerOfGray powers
                && powers.isPiloting()) {
            return powers.getPilotingStand();
        }
        return null;
    }

    @Shadow
    @Final
    private Minecraft minecraft;
    @Shadow
    @Final
    private SmoothDouble smoothTurnX;
    @Shadow
    @Final
    private SmoothDouble smoothTurnY;
    @Shadow
    private double accumulatedDX;
    @Shadow
    private double accumulatedDY;
    @Shadow
    private double lastMouseEventTime;
    @Shadow
    public abstract boolean isMouseGrabbed();
}
