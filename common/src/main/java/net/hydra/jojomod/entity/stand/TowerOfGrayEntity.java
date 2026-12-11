

package net.hydra.jojomod.entity.stand;

import net.hydra.jojomod.event.powers.StandUser;
import net.hydra.jojomod.util.C2SPacketUtil;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class TowerOfGrayEntity extends FollowingStandEntity {

    private static final EntityDataAccessor<Boolean> FLIGHT_MODE = SynchedEntityData.defineId(
            TowerOfGrayEntity.class, EntityDataSerializers.BOOLEAN);

    public static final byte
            SKIN_ANIME = 1,
            SKIN_MANGA = 2,
            SKIN_GOLDEN_SCARAB = 3,
            SKIN_COCKROACH = 4,
            SKIN_GREEN = 5,
            SKIN_FAMICOM = 6;
    
    public static final byte
            TOWER_IDLE_RIGHT = 88,
            TOWER_IDLE_LEFT = 89,
            TOWER_FORWARD = 90,
            TOWER_FORWARD_RIGHT = 91,
            TOWER_FORWARD_LEFT = 92,
            TOWER_BACKWARDS = 93,
            TOWER_BACKWARDS_RIGHT = 94,
            TOWER_BACKWARDS_LEFT = 95,
            TOWER_WALK = 96,
            TOWER_NEEDLE_OFF = 97,
            TOWER_ATTACK1 = 98,
            TOWER_ATTACK2 = 99,
            TOWER_FLIGHTPOSE = 100,
            TOWER_POSE = 101;

    // Flight and static pose
    public final AnimationState towerFlightPose = new AnimationState();
    public final AnimationState towerPose = new AnimationState();

    // Idle animations
    public final AnimationState towerIdle = new AnimationState();
    public final AnimationState towerIdleRight = new AnimationState();
    public final AnimationState towerIdleLeft = new AnimationState();

    // Forward animations
    public final AnimationState towerForward = new AnimationState();
    public final AnimationState towerForwardRight = new AnimationState();
    public final AnimationState towerForwardLeft = new AnimationState();

    // Backwards animations
    public final AnimationState towerBackwards = new AnimationState();
    public final AnimationState towerBackwardsRight = new AnimationState();
    public final AnimationState towerBackwardsLeft = new AnimationState();

    // Other animations
    public final AnimationState towerWalk = new AnimationState();
    public final AnimationState towerNeedleOff = new AnimationState();
    public final AnimationState towerAttack1 = new AnimationState();
    public final AnimationState towerAttack2 = new AnimationState();

    public TowerOfGrayEntity(EntityType<? extends Mob> entityType, Level world) {
        super(entityType, world);
    }

    @Override
    public boolean hasNoPhysics() {
        return false;
    }

    @Override
    public boolean lockPos() {
        return false;
    }

    public boolean isFlightMode() {
        return this.entityData.get(FLIGHT_MODE);
    }

    public void setFlightMode(boolean flightMode) {
        this.entityData.set(FLIGHT_MODE, flightMode);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(FLIGHT_MODE, false);
    }

    @Override
    public float getIdleYOffsetModified() {
        LivingEntity user = this.getFollowing();
        return super.getIdleYOffsetModified()
                + 0.35F
                + (user != null && !user.onGround() && !this.isRemoteControlled() ? 1.0F : 0.0F);
    }

    @Override
    public boolean isNoGravity() {
        return (this.isRemoteControlled() && this.isFlightMode()) || super.isNoGravity();
    }

    @Override
    public boolean isControlledByLocalInstance() {
        LivingEntity user = this.getUser();
        if (user != null) {
            StandUser userData = (StandUser) user;
            if (userData.roundabout$getStandPowers().isPiloting()
                    && userData.roundabout$getStandPowers().getPilotingStand() == this) {
                return user instanceof Player player ? player.isLocalPlayer() : this.isEffectiveAi();
            }
        }
        return super.isControlledByLocalInstance();
    }

    @Override
    public void travel(Vec3 movement) {
        super.travel(movement);
        if (this.isControlledByLocalInstance() && this.getUser() instanceof Player
                && this.level().isClientSide()) {
            C2SPacketUtil.updatePilot(this);
        }
    }

    @Override
    public void setupAnimationStates() {
        super.setupAnimationStates();

        byte animation = this.getAnimation();
        LivingEntity user = this.getUser();
        boolean piloting = this.isRemoteControlled();
        boolean flightMode = piloting && this.isFlightMode();
        boolean groundMode = piloting && !flightMode;
        Vec3 movement = piloting ? this.getDeltaMovement()
                : user == null ? Vec3.ZERO : user.getDeltaMovement();
        boolean horizontalMoving = movement.horizontalDistanceSqr() > 0.0004;
        boolean moving = horizontalMoving || Math.abs(movement.y) > 0.02;
        boolean grounded = piloting ? !flightMode && this.onGround()
                : user != null && user.onGround();
        boolean airborne = piloting ? flightMode : user != null && !grounded;
        boolean locomotionAnimation = animation == IDLE || animation == TOWER_WALK
                || animation == TOWER_POSE;
        boolean walking = !flightMode && (grounded || groundMode) && (animation == TOWER_WALK
                || animation == IDLE && moving);
        boolean flying = locomotionAnimation && airborne && horizontalMoving;

        double forward = 0.0;
        double strafe = 0.0;
        if (flying) {
            double yaw = Math.toRadians(piloting ? this.getYRot() : user.getYRot());
            double x = movement.x;
            double z = movement.z;
            forward = -x * Math.sin(yaw) + z * Math.cos(yaw);
            strafe = x * Math.cos(yaw) + z * Math.sin(yaw);
        }

        updateTowerAnimation(this.towerFlightPose,
                animation == TOWER_FLIGHTPOSE
                        || locomotionAnimation && airborne && !horizontalMoving);

        updateTowerAnimation(this.towerPose,
                animation == TOWER_POSE && !airborne || animation == IDLE
                        && (user == null || grounded && !moving || groundMode && !horizontalMoving));

        updateTowerAnimation(this.towerIdle,
                animation == IDLE && airborne && !moving && !piloting
                        && user != null && !user.isFallFlying() && !user.isSwimming()
                        && !this.towerFlightPose.isStarted());

        updateTowerAnimation(this.towerIdleRight,
                animation == TOWER_IDLE_RIGHT || flying && Math.abs(strafe) > Math.abs(forward)
                        && strafe < 0.0);

        updateTowerAnimation(this.towerIdleLeft,
                animation == TOWER_IDLE_LEFT || flying && Math.abs(strafe) > Math.abs(forward)
                        && strafe > 0.0);

        updateTowerAnimation(this.towerForward,
                animation == TOWER_FORWARD || flying && forward > 0.0
                        && Math.abs(strafe) <= Math.abs(forward) * 0.5);

        updateTowerAnimation(this.towerForwardRight,
                animation == TOWER_FORWARD_RIGHT || flying && forward > 0.0
                        && strafe < -Math.abs(forward) * 0.5);

        updateTowerAnimation(this.towerForwardLeft,
                animation == TOWER_FORWARD_LEFT || flying && forward > 0.0
                        && strafe > Math.abs(forward) * 0.5);

        updateTowerAnimation(this.towerBackwards,
                animation == TOWER_BACKWARDS || flying && forward < 0.0
                        && Math.abs(strafe) <= Math.abs(forward) * 0.5);

        updateTowerAnimation(this.towerBackwardsRight,
                animation == TOWER_BACKWARDS_RIGHT || flying && forward < 0.0
                        && strafe < -Math.abs(forward) * 0.5);

        updateTowerAnimation(this.towerBackwardsLeft,
                animation == TOWER_BACKWARDS_LEFT || flying && forward < 0.0
                        && strafe > Math.abs(forward) * 0.5);

        updateTowerAnimation(this.towerWalk,
                walking);

        updateTowerAnimation(this.towerNeedleOff,
                animation != TOWER_ATTACK1 && animation != TOWER_ATTACK2);

        updateTowerAnimation(this.towerAttack1,
                animation == TOWER_ATTACK1);

        updateTowerAnimation(this.towerAttack2,
                animation == TOWER_ATTACK2);
    }

    private void updateTowerAnimation(AnimationState state, boolean active) {
        if (active) {
            state.startIfStopped(this.tickCount);
        } else {
            state.stop();
        }
    }
}
