package net.hydra.jojomod.mixin;

import net.hydra.jojomod.access.ITongueEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class TongueStateMixin implements ITongueEntity {
    @Unique
    private static final EntityDataAccessor<Boolean> ROUNDABOUT$TONGUE_REMOVED =
            SynchedEntityData.defineId(LivingEntity.class, EntityDataSerializers.BOOLEAN);
    @Unique
    private boolean roundabout$wasSilentBeforeTongueRemoval;

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void roundabout$defineTongueData(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!self.getEntityData().hasItem(ROUNDABOUT$TONGUE_REMOVED)) {
            self.getEntityData().define(ROUNDABOUT$TONGUE_REMOVED, false);
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void roundabout$saveTongueData(CompoundTag tag, CallbackInfo ci) {
        if (!this.roundabout$hasTongue()) {
            tag.putBoolean("roundabout.tongueRemoved", true);
            tag.putBoolean("roundabout.wasSilentBeforeTongueRemoval",
                    this.roundabout$wasSilentBeforeTongueRemoval);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void roundabout$readTongueData(CompoundTag tag, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        boolean tongueRemoved = tag.getBoolean("roundabout.tongueRemoved");
        self.getEntityData().set(ROUNDABOUT$TONGUE_REMOVED, tongueRemoved);
        this.roundabout$wasSilentBeforeTongueRemoval = tongueRemoved
                && tag.getBoolean("roundabout.wasSilentBeforeTongueRemoval");
        if (tongueRemoved) {
            self.setSilent(true);
        }
    }

    @Inject(method = "die", at = @At("HEAD"))
    private void roundabout$restoreTongueOnPlayerDeath(DamageSource source, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self instanceof Player && !self.level().isClientSide) {
            this.roundabout$restoreTongue();
        }
    }

    @Override
    @Unique
    public boolean roundabout$hasTongue() {
        return !((LivingEntity) (Object) this).getEntityData().get(ROUNDABOUT$TONGUE_REMOVED);
    }

    @Override
    @Unique
    public boolean roundabout$removeTongue() {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide || !this.roundabout$hasTongue()) {
            return false;
        }
        this.roundabout$wasSilentBeforeTongueRemoval = self.isSilent();
        self.getEntityData().set(ROUNDABOUT$TONGUE_REMOVED, true);
        self.setSilent(true);
        return true;
    }

    @Override
    @Unique
    public void roundabout$restoreTongue() {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide || this.roundabout$hasTongue()) {
            return;
        }
        self.getEntityData().set(ROUNDABOUT$TONGUE_REMOVED, false);
        self.setSilent(this.roundabout$wasSilentBeforeTongueRemoval);
        this.roundabout$wasSilentBeforeTongueRemoval = false;
    }
}