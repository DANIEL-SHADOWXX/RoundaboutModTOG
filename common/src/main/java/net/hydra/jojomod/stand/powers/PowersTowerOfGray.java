

package net.hydra.jojomod.stand.powers;

import com.google.common.collect.Lists;
import net.hydra.jojomod.access.IPlayerEntity;
import net.hydra.jojomod.access.ITongueEntity;
import net.hydra.jojomod.client.ClientUtil;
import net.hydra.jojomod.client.KeyboardPilotInput;
import net.hydra.jojomod.client.StandIcons;
import net.hydra.jojomod.entity.ModEntities;
import net.hydra.jojomod.entity.stand.StandEntity;
import net.hydra.jojomod.entity.stand.TowerOfGrayEntity;
import net.hydra.jojomod.event.AbilityIconInstance;
import net.hydra.jojomod.event.index.OffsetIndex;
import net.hydra.jojomod.event.index.PacketDataIndex;
import net.hydra.jojomod.event.index.PowerIndex;
import net.hydra.jojomod.event.powers.DamageHandler;
import net.hydra.jojomod.event.powers.StandPowers;
import net.hydra.jojomod.stand.powers.elements.PowerContext;
import net.hydra.jojomod.stand.powers.presets.NewPunchingStand;
import net.hydra.jojomod.util.MainUtil;
import net.hydra.jojomod.util.gravity.GravityAPI;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;
import java.util.List;

public class PowersTowerOfGray extends NewPunchingStand {
    private static final byte SWARM_ZONE = 110;
    private static final byte TONGUE_LUNGE = 111;
    private static final byte CONTROL_DASH = 112;
    private static final int MAX_PILOT_RANGE = 32;

    private boolean nextAttackUsesSecondAnimation;
    private int pilotSpeedLevel;
    private boolean controlledLunge;
    private boolean tongueAttack;
    private boolean pilotCameraActive;
    private int moveTicks;
    private Vec3 lungeDirection = Vec3.ZERO;
    private ItemStack lungeHeldItem = ItemStack.EMPTY;

    public PowersTowerOfGray(LivingEntity self) {
        super(self);
    }

    @Override
    public StandPowers generateStandPowers(LivingEntity entity) {
        return new PowersTowerOfGray(entity);
    }

    @Override
    public StandEntity getNewStandEntity() {
        return ModEntities.TOWER_OF_GRAY.create(this.getSelf().level());
    }

    @Override
    public boolean interceptAttack() {
        return true;
    }

    @Override
    public boolean isMiningStand() {
        return true;
    }

    public boolean canGuard() {
        return !this.isBarraging() && !this.isClashing();
    }

    @Override
    public boolean interceptGuard() {
        return true;
    }

    @Override
    public void renderIcons(GuiGraphics context, int x, int y) {
        super.renderIcons(context, x, y);
        this.setSkillIcon(context, x, y, 1, this.isPiloting()
                ? StandIcons.TOWER_OF_GRAY_REMOTE_MOVE : StandIcons.TOWER_OF_GRAY_ZONE_DAMAGE,
                PowerIndex.SKILL_1);
        this.setSkillIcon(context, x, y, 2, StandIcons.TOWER_OF_GRAY_TONGUE_LUNGE, PowerIndex.SKILL_2);
        ResourceLocation skillThreeIcon = !this.isPiloting()
                ? (isHumanFalling() ? StandIcons.TOWER_OF_GRAY_FLOATING_PASSIVE : StandIcons.WHITESNAKE_DASH)
                : this.isHoldingSneak() ? getFlightToggleIcon() : getPilotSpeedIcon();
        this.setSkillIcon(context, x, y, 3, skillThreeIcon, PowerIndex.SKILL_3);
        this.setSkillIcon(context, x, y, 4, this.isPiloting()
                ? StandIcons.TOWER_OF_GRAY_PILOT_TOW
                : StandIcons.TOWER_OF_GRAY_PILOT, PowerIndex.SKILL_4);
    }

    private ResourceLocation getPilotSpeedIcon() {
        return switch (this.pilotSpeedLevel) {
            case 1 -> StandIcons.TOWER_OF_GRAY_MOVE_2;
            case 2 -> StandIcons.TOWER_OF_GRAY_MOVE_3;
            default -> StandIcons.TOWER_OF_GRAY_MOVE_1;
        };
    }

    private ResourceLocation getFlightToggleIcon() {
        TowerOfGrayEntity stand = this.getTowerOfGray();
        return stand != null && stand.isFlightMode()
                ? StandIcons.TOWER_OF_GRAY_SHIFT_C_GROUND
                : StandIcons.TOWER_OF_GRAY_SHIFT_C_FLY;
    }

    private byte getLoosePilotOffset() {
        return this.isPiloting() ? OffsetIndex.LOOSE_NOLEAN : OffsetIndex.LOOSE;
    }

    private boolean isHumanFalling() {
        return !this.isPiloting() && this.getSelf() instanceof Player player && isFalling(player);
    }

    @Override
    public List<AbilityIconInstance> drawGUIIcons(GuiGraphics context, float delta, int mouseX, int mouseY,
                                                   int leftPos, int topPos, byte level, boolean bypass) {
        List<AbilityIconInstance> icons = Lists.newArrayList();
        boolean falling = isHumanFalling();
        icons.add(this.drawSingleGUIIcon(context, 18, leftPos + 20, topPos + 80, 0,
                "ability.roundabout.tower_of_gray_zone_damage", "instruction.roundabout.press_skill",
                StandIcons.TOWER_OF_GRAY_ZONE_DAMAGE, 1, level, bypass));
        icons.add(this.drawSingleGUIIcon(context, 18, leftPos + 39, topPos + 80, 0,
                "ability.roundabout.tower_of_gray_tongue_lunge", "instruction.roundabout.press_skill",
                StandIcons.TOWER_OF_GRAY_TONGUE_LUNGE, 2, level, bypass));
        icons.add(this.drawSingleGUIIcon(context, 18, leftPos + 58, topPos + 80, 0,
                falling ? "ability.roundabout.tower_of_gray_slow_fall" : "ability.roundabout.tower_of_gray_dash",
                falling ? "instruction.roundabout.press_skill_falling" : "instruction.roundabout.press_skill",
                falling ? StandIcons.TOWER_OF_GRAY_FLOATING_PASSIVE : StandIcons.WHITESNAKE_DASH,
                3, level, bypass));
        icons.add(this.drawSingleGUIIcon(context, 18, leftPos + 77, topPos + 80, 0,
                "ability.roundabout.tower_of_gray_pilot", "instruction.roundabout.press_skill",
                this.isPiloting() ? StandIcons.TOWER_OF_GRAY_PILOT_TOW : StandIcons.TOWER_OF_GRAY_PILOT,
                4, level, bypass));

        icons.add(this.drawSingleGUIIcon(context, 18, leftPos + 20, topPos + 99, 0,
                "ability.roundabout.tower_of_gray_right_click_control", "instruction.roundabout.press_block",
                StandIcons.TOWER_OF_GRAY_CONTROL_MODE, 0, level, bypass));
        icons.add(this.drawSingleGUIIcon(context, 18, leftPos + 39, topPos + 99, 0,
                "ability.roundabout.tower_of_gray_remote_move", "instruction.roundabout.press_skill",
                StandIcons.TOWER_OF_GRAY_REMOTE_MOVE, 1, level, bypass));
        icons.add(this.drawSingleGUIIcon(context, 18, leftPos + 58, topPos + 99, 0,
                "ability.roundabout.tower_of_gray_speed", "instruction.roundabout.press_skill",
                this.getPilotSpeedIcon(), 3, level, bypass));

        icons.add(this.drawSingleGUIIcon(context, 18, leftPos + 20, topPos + 118, 0,
                "ability.roundabout.tower_of_gray_basic_attack", "instruction.roundabout.press_attack",
                StandIcons.WHITESNAKE_PUNCH, 0, level, bypass));
        icons.add(this.drawSingleGUIIcon(context, 18, leftPos + 39, topPos + 118, 0,
                this.isPiloting() ? (this.getTowerOfGray() != null && this.getTowerOfGray().isFlightMode()
                        ? "ability.roundabout.tower_of_gray_ground_mode"
                        : "ability.roundabout.tower_of_gray_flight_mode")
                        : "ability.roundabout.tower_of_gray_dash",
                "instruction.roundabout.press_skill_crouch", getFlightToggleIcon(), 3, level, bypass));
        icons.add(this.drawSingleGUIIcon(context, 18, leftPos + 58, topPos + 118, 0,
                "ability.roundabout.tower_of_gray_lick", "instruction.roundabout.passive",
                StandIcons.TOWER_OF_GRAY_LICK, 0, level, bypass));
        icons.add(this.drawSingleGUIIcon(context, 18, leftPos + 77, topPos + 118, 0,
                "ability.roundabout.tower_of_gray_slow_fall", "instruction.roundabout.press_skill_falling",
                StandIcons.TOWER_OF_GRAY_FLOATING_PASSIVE, 3, level, bypass));
        return icons;
    }

    @Override
    public boolean setPowerAttack() {
        if (this.isPiloting()) {
            return false;
        }
        boolean useSecondAnimation = nextAttackUsesSecondAnimation;
        this.setAttackTime(0);
        this.attackTimeMax = useSecondAnimation ? 10 : 15;
        this.setAttackTimeDuring(0);
        this.activePowerPhase = 1;
        this.setActivePower(PowerIndex.ATTACK);
        this.poseStand(OffsetIndex.FOLLOW);
        this.animateStand(useSecondAnimation
                ? TowerOfGrayEntity.TOWER_ATTACK2
                : TowerOfGrayEntity.TOWER_ATTACK1);
        nextAttackUsesSecondAnimation = !nextAttackUsesSecondAnimation;
        return true;
    }

    @Override
    public boolean canAttack() {
        if (this.attackTimeDuring <= -1 || this.getActivePower() == PowerIndex.NONE) {
            return this.attackTime >= this.attackTimeMax;
        }
        return false;
    }

    @Override
    public void punchImpact(Entity entity) {
        this.setAttackTimeDuring(-10);
        if (entity instanceof LivingEntity target && this.isValidTarget(target)) {
            TowerOfGrayEntity stand = this.getTowerOfGray();
            if (stand != null && target.distanceTo(stand) <= this.getReach() + 1.5F) {
                this.hitWithTongue(stand, target, 4.0F, 0.5D);
            }
        }
    }

    @Override
    public void powerActivate(PowerContext context) {
        switch (context) {
            case SKILL_1_NORMAL, SKILL_1_CROUCH, SKILL_1_GUARD, SKILL_1_CROUCH_GUARD -> activatePower(PowerIndex.POWER_1);
            case SKILL_2_NORMAL, SKILL_2_CROUCH, SKILL_2_GUARD, SKILL_2_CROUCH_GUARD -> activatePower(PowerIndex.POWER_2);
            case SKILL_3_CROUCH -> activatePower(PowerIndex.POWER_3_SNEAK);
            case SKILL_3_NORMAL, SKILL_3_GUARD, SKILL_3_CROUCH_GUARD -> activatePower(PowerIndex.POWER_3);
            case SKILL_4_NORMAL, SKILL_4_CROUCH, SKILL_4_GUARD, SKILL_4_CROUCH_GUARD -> toggleRemoteControl();
            default -> {
            }
        }
    }

    private void activatePower(byte power) {
        this.tryPower(power, true);
        this.tryPowerPacket(power);
    }

    @Override
    public boolean setPowerOther(int move, int lastMove) {
        if (move == PowerIndex.POWER_1) {
            return this.isPiloting() ? startControlledDash() : startSwarmZone();
        }
        if (move == PowerIndex.POWER_2) {
            return startTongueLunge();
        }
        if (move == PowerIndex.POWER_3_SNEAK) {
            if (this.isPiloting()) {
                TowerOfGrayEntity stand = this.getTowerOfGray();
                if (stand != null) {
                    stand.setFlightMode(!stand.isFlightMode());
                    if (!stand.isFlightMode()) {
                        stand.setDeltaMovement(stand.getDeltaMovement().x, 0.0D,
                                stand.getDeltaMovement().z);
                    }
                }
            } else if (this.getSelf().level().isClientSide) {
                this.dash();
            }
            return true;
        }
        if (move == PowerIndex.POWER_3) {
            if (this.isPiloting()) {
                this.pilotSpeedLevel = (this.pilotSpeedLevel + 1) % 3;
            } else if (this.getSelf() instanceof Player player && isFalling(player)) {
                if (!this.getSelf().level().isClientSide) {
                    player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,
                            20, 0, false, false, false));
                }
            } else if (this.getSelf().level().isClientSide) {
                this.dash();
            }
            return true;
        }
        if (move == PowerIndex.POWER_4) {
            if (this.getSelf().level().isClientSide) {
                toggleRemoteControl();
            }
            return true;
        }
        return super.setPowerOther(move, lastMove);
    }

    @Override
    public boolean buttonInputGuard(boolean keyIsDown, Options options) {
        if (!this.isGuarding() && this.canGuard()) {
            this.tryPower(PowerIndex.GUARD, true);
            this.tryPowerPacket(PowerIndex.GUARD);
            return true;
        }
        return false;
    }

    @Override
    public void tickPower() {
        super.tickPower();
        TowerOfGrayEntity stand = getTowerOfGray();
        if (this.getSelf().level().isClientSide) {
            updatePilotCamera();
            return;
        }

        if (stand != null && !this.isPiloting() && this.activePower == PowerIndex.NONE
                && stand.getOffsetType() != OffsetIndex.FOLLOW_NOLEAN) {
            this.poseStand(OffsetIndex.FOLLOW_NOLEAN);
        }

        if (stand != null && isAttackInept(this.activePower)
                && (this.activePower == SWARM_ZONE || this.activePower == TONGUE_LUNGE
                || this.activePower == CONTROL_DASH)) {
            finishMove(stand);
            return;
        }
        if (this.isPiloting() && stand != null
                && this.getSelf().distanceToSqr(stand) > MAX_PILOT_RANGE * MAX_PILOT_RANGE) {
            setPiloting(0);
        }
        if (stand == null) {
            returnHeldItem(null);
            return;
        }

        if (this.activePower == SWARM_ZONE) {
            tickSwarmZone(stand);
        } else if (this.activePower == TONGUE_LUNGE || this.activePower == CONTROL_DASH) {
            tickLunge(stand);
        }
    }

    private boolean startSwarmZone() {
        TowerOfGrayEntity stand = getTowerOfGray();
        if (stand == null) {
            return false;
        }
        this.moveTicks = 0;
        this.setActivePower(SWARM_ZONE);
        this.setAttackTimeDuring(0);
        this.poseStand(this.getLoosePilotOffset());
        this.animateStand(TowerOfGrayEntity.TOWER_FLIGHTPOSE);
        return true;
    }

    private boolean startTongueLunge() {
        TowerOfGrayEntity stand = getTowerOfGray();
        if (stand == null) {
            return false;
        }
        this.tongueAttack = true;
        this.controlledLunge = this.isPiloting();
        this.moveTicks = 0;
        this.lungeDirection = (this.controlledLunge ? stand.getLookAngle() : this.getSelf().getLookAngle()).normalize();
        this.setActivePower(this.controlledLunge ? CONTROL_DASH : TONGUE_LUNGE);
        this.setAttackTimeDuring(0);
        this.poseStand(this.getLoosePilotOffset());
        if (!this.controlledLunge) {
            Vec3 launchPosition = stand.position().add(this.lungeDirection.scale(1.25D));
            if (stand.level().clip(new ClipContext(stand.position(), launchPosition,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, stand)).getType() != HitResult.Type.BLOCK) {
                stand.setPos(launchPosition);
            }
        }
        collectItem(stand, stand.getBoundingBox().inflate(1.5D));
        this.animateStand(TowerOfGrayEntity.TOWER_ATTACK1);
        return true;
    }

    private boolean startControlledDash() {
        TowerOfGrayEntity stand = getTowerOfGray();
        if (stand == null || !this.isPiloting()) {
            return false;
        }
        this.tongueAttack = false;
        this.controlledLunge = true;
        this.moveTicks = 0;
        this.lungeDirection = stand.getLookAngle().normalize();
        this.setActivePower(CONTROL_DASH);
        this.setAttackTimeDuring(0);
        this.poseStand(this.getLoosePilotOffset());
        this.animateStand(TowerOfGrayEntity.TOWER_FORWARD);
        return true;
    }

    private void tickSwarmZone(TowerOfGrayEntity stand) {
        this.moveTicks++;
        if (this.moveTicks >= 80) {
            finishMove(stand);
            return;
        }

        double angle = this.moveTicks * 0.48;
        Vec3 center = this.getSelf().position().add(0, this.getSelf().getBbHeight() * 0.55, 0);
        Vec3 previousPosition = stand.position();
        stand.setPos(center.add(Math.cos(angle) * 3.0,
                Math.sin(angle * 1.7) * 1.2,
                Math.sin(angle) * 3.0));
        if (MainUtil.isCollidingWithAnyBlock(stand)) {
            stand.setPos(previousPosition);
        }
        stand.setYRot((float) (Math.toDegrees(angle) + 90.0));

        if (this.moveTicks % 12 == 0) {
            for (LivingEntity target : stand.level().getEntitiesOfClass(LivingEntity.class,
                    stand.getBoundingBox().inflate(1.75), this::isValidTarget)) {
                hitWithTongue(stand, target, 3.0F, 0.65D);
            }
        }
        if (this.moveTicks % 4 == 0) {
            deflectProjectiles(stand);
        }
    }

    private void tickLunge(TowerOfGrayEntity stand) {
        this.moveTicks++;
        int windup = this.controlledLunge ? 0 : 6;
        if (this.moveTicks <= windup) {
            return;
        }

        double speed = this.controlledLunge ? 1.1D : 0.9D;
        Vec3 previousPosition = stand.position();
        Vec3 nextPosition = previousPosition.add(this.lungeDirection.scale(speed));
        if (stand.level().clip(new ClipContext(previousPosition, nextPosition,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, stand)).getType() == HitResult.Type.BLOCK) {
            finishMove(stand);
            return;
        }
        AABB sweep = stand.getBoundingBox().expandTowards(this.lungeDirection.scale(speed)).inflate(0.75D);
        stand.setPos(nextPosition);
        if (this.lungeDirection.horizontalDistanceSqr() > 0.0001D) {
            stand.setYRot((float) (Math.toDegrees(Math.atan2(-this.lungeDirection.x, this.lungeDirection.z))));
        }
        collectItem(stand, sweep.inflate(0.75D));

        boolean hitTarget = false;
        for (LivingEntity target : stand.level().getEntitiesOfClass(LivingEntity.class,
                sweep, this::isValidTarget)) {
            float damage = this.controlledLunge ? 8.0F : 6.0F;
            if (this.tongueAttack && isPassiveCreature(target)) {
                damage = Math.max(damage, target.getMaxHealth() * 100.0F);
            }
            if (hitWithTongue(stand, target, damage, 1.0D)) {
                hitTarget = true;
                if (this.tongueAttack && canHaveTongue(target)
                        && target instanceof ITongueEntity tongueTarget
                        && tongueTarget.roundabout$removeTongue()) {
                    dropTongueItem(target);
                }
            }
        }
        if (hitTarget) {
            finishMove(stand);
            return;
        }

        if (this.moveTicks >= (this.controlledLunge ? 12 : 30)) {
            finishMove(stand);
        }
    }

    private boolean isValidTarget(LivingEntity target) {
        return target != this.getSelf() && target != this.getTowerOfGray()
                && target.isAlive() && !target.isAlliedTo(this.getSelf());
    }

    private boolean isPassiveCreature(LivingEntity target) {
        MobCategory category = target.getType().getCategory();
        return category != MobCategory.MONSTER && category != MobCategory.MISC;
    }

    private boolean canHaveTongue(LivingEntity target) {
        EntityType<?> type = target.getType();
        return type != EntityType.SKELETON
                && type != EntityType.STRAY
                && type != EntityType.WITHER_SKELETON
                && type != EntityType.SKELETON_HORSE
                && type != EntityType.BEE
                && type != EntityType.SPIDER
                && type != EntityType.CAVE_SPIDER
                && type != EntityType.SILVERFISH
                && type != EntityType.ENDERMITE
                && type != EntityType.BLAZE
                && type != EntityType.SHULKER
                && type != EntityType.CREEPER
                && type != EntityType.SLIME
                && type != EntityType.MAGMA_CUBE
                && type != EntityType.IRON_GOLEM
                && type != EntityType.SNOW_GOLEM
                && type != EntityType.WITHER;
    }

    private boolean hitWithTongue(TowerOfGrayEntity stand, LivingEntity target, float damage, double knockback) {
        if (target.level().isClientSide || !this.isValidTarget(target)) {
            return false;
        }
        if (!DamageHandler.StandDamageEntity(target, damage, this.getSelf())) {
            return false;
        }
        MainUtil.makeBleed(target, 0, 100, this.getSelf());
        Vec3 away = target.position().subtract(stand.position()).normalize();
        target.setDeltaMovement(target.getDeltaMovement().add(away.scale(knockback).add(0, 0.2D, 0)));
        target.hurtMarked = true;
        return true;
    }

    private void dropTongueItem(LivingEntity target) {
        ItemStack tongue = new ItemStack(net.hydra.jojomod.item.ModItems.TOWER_OF_GRAY_TONGUE);
        ItemEntity tongueDrop = new ItemEntity(target.level(), target.getX(), target.getY() + target.getBbHeight() * 0.5D,
                target.getZ(), tongue);
        tongueDrop.setDefaultPickUpDelay();
        target.level().addFreshEntity(tongueDrop);
    }

    private void deflectProjectiles(TowerOfGrayEntity stand) {
        for (Projectile projectile : stand.level().getEntitiesOfClass(Projectile.class,
                stand.getBoundingBox().inflate(2.0), projectile -> projectile.getOwner() != this.getSelf())) {
            Vec3 velocity = projectile.getDeltaMovement();
            if (velocity.lengthSqr() > 0.0001D) {
                projectile.setDeltaMovement(velocity.scale(-1.0D));
                projectile.setOwner(this.getSelf());
                projectile.hurtMarked = true;
            }
        }
    }

    private void collectItem(TowerOfGrayEntity stand) {
        collectItem(stand, stand.getBoundingBox().inflate(1.25D));
    }

    private void collectItem(TowerOfGrayEntity stand, AABB searchArea) {
        if (stand.level().isClientSide || !this.lungeHeldItem.isEmpty()) {
            return;
        }
        List<ItemEntity> items = stand.level().getEntitiesOfClass(ItemEntity.class,
                searchArea);
        for (ItemEntity item : items) {
            if (!item.isAlive() || item.isRemoved() || item.getItem().isEmpty()) {
                continue;
            }
            this.lungeHeldItem = item.getItem().copy();
            item.setItem(ItemStack.EMPTY);
            item.discard();
            break;
        }
    }

    private void finishMove(TowerOfGrayEntity stand) {
        returnHeldItem(stand);
        stand.setDeltaMovement(Vec3.ZERO);
        this.setActivePower(PowerIndex.NONE);
        this.setAttackTimeDuring(-1);
        this.poseStand(this.isPiloting() ? OffsetIndex.LOOSE_NOLEAN : OffsetIndex.FOLLOW_NOLEAN);
        this.animateStand(StandEntity.IDLE);
        this.moveTicks = 0;
        this.controlledLunge = false;
        this.tongueAttack = false;
    }

    private void returnHeldItem(TowerOfGrayEntity stand) {
        if (this.getSelf().level().isClientSide) {
            return;
        }
        ItemStack heldItem = this.lungeHeldItem;
        if (!heldItem.isEmpty()) {
            this.lungeHeldItem = ItemStack.EMPTY;
            if (this.getSelf() instanceof Player player) {
                if (!player.getInventory().add(heldItem)) {
                    player.drop(heldItem, false);
                }
            } else if (stand != null) {
                stand.spawnAtLocation(heldItem);
            } else {
                this.getSelf().spawnAtLocation(heldItem);
            }
        }
    }

    @Override
    public boolean setPowerNone() {
        boolean interruptingMove = this.activePower == SWARM_ZONE || this.activePower == TONGUE_LUNGE
                || this.activePower == CONTROL_DASH;
        TowerOfGrayEntity stand = interruptingMove ? getTowerOfGray() : null;
        boolean result = super.setPowerNone();
        if (interruptingMove) {
            returnHeldItem(stand);
        }
        if (stand != null) {
            stand.setDeltaMovement(Vec3.ZERO);
            this.poseStand(this.isPiloting() ? OffsetIndex.LOOSE_NOLEAN : OffsetIndex.FOLLOW_NOLEAN);
            this.moveTicks = 0;
            this.controlledLunge = false;
            this.tongueAttack = false;
        } else if (this.isPiloting()) {
            this.poseStand(OffsetIndex.LOOSE_NOLEAN);
        }
        return result;
    }

    private TowerOfGrayEntity getTowerOfGray() {
        StandEntity stand = this.getStandEntity(this.getSelf());
        return stand instanceof TowerOfGrayEntity tower ? tower : null;
    }

    private boolean isFalling(Player player) {
        Vec3 gravity = Vec3.atLowerCornerOf(GravityAPI.getGravityDirection(player).getNormal());
        return !player.onGround() && player.getDeltaMovement().dot(gravity) > 0.02D;
    }

    private void toggleRemoteControl() {
        if (!(this.getSelf() instanceof Player)) {
            return;
        }
        TowerOfGrayEntity stand = getTowerOfGray();
        int id = this.isPiloting() || stand == null ? 0 : stand.getId();
        setPiloting(id);
        tryIntToServerPacket(PacketDataIndex.INT_UPDATE_PILOT, id);
    }

    @Override
    public boolean isPiloting() {
        if (this.getSelf() instanceof Player player) {
            int controlling = ((IPlayerEntity) player).roundabout$getControlling();
            StandEntity stand = this.getStandEntity(this.getSelf());
            return stand != null && controlling == stand.getId();
        }
        return false;
    }

    @Override
    public void setPiloting(int id) {
        if (!(this.getSelf() instanceof Player player)) {
            return;
        }
        IPlayerEntity playerEntity = (IPlayerEntity) player;
        Entity target = player.level().getEntity(id);
        TowerOfGrayEntity stand = getTowerOfGray();
        if (id != 0 && target == stand && stand != null
                && player.distanceToSqr(stand) <= MAX_PILOT_RANGE * MAX_PILOT_RANGE) {
            stand.setFlightMode(false);
            this.poseStand(OffsetIndex.LOOSE_NOLEAN);
            playerEntity.roundabout$setIsControlling(id);
        } else {
            if (stand != null) {
                stand.setFlightMode(false);
            }
            playerEntity.roundabout$setIsControlling(0);
            this.poseStand(OffsetIndex.FOLLOW_NOLEAN);
        }
    }

    @Override
    public int getMaxPilotRange() {
        return MAX_PILOT_RANGE;
    }

    private void updatePilotCamera() {
        if (!(this.getSelf() instanceof Player player) || !player.isLocalPlayer()) {
            return;
        }
        TowerOfGrayEntity stand = getTowerOfGray();
        boolean withinRange = stand != null && stand.isAlive() && !stand.isRemoved()
                && player.distanceToSqr(stand) <= MAX_PILOT_RANGE * MAX_PILOT_RANGE;
        if (this.isPiloting() && withinRange) {
            ClientUtil.setCameraEntity(stand);
            this.pilotCameraActive = true;
            return;
        }
        if (this.isPiloting()) {
            ((IPlayerEntity) player).roundabout$setIsControlling(0);
            this.tryIntToServerPacket(PacketDataIndex.INT_UPDATE_PILOT, 0);
        }
        if (this.pilotCameraActive) {
            ClientUtil.setCameraEntity(null);
            this.pilotCameraActive = false;
        }
    }

    @Override
    public boolean canPilotPlaceBlock(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof BlockItem;
    }

    @Override
    public int getPilotPlaceRange() {
        return 4;
    }

    @Override
    public float getPickMiningSpeed() {
        return this.isPiloting() ? 2.0F : super.getPickMiningSpeed();
    }

    @Override
    public int getMiningLevel() {
        return this.isPiloting() ? 3 : super.getMiningLevel();
    }

    @Override
    public boolean setPowerMining(int lastMove) {
        if (!this.isPiloting()) {
            return super.setPowerMining(lastMove);
        }
        this.attackTimeDuring = 0;
        this.setActivePower(PowerIndex.MINING);
        this.poseStand(OffsetIndex.LOOSE_NOLEAN);
        this.animateStand(StandEntity.MINING_BARRAGE);
        return true;
    }

    @Override
    public void pilotStandControls(KeyboardPilotInput input, LivingEntity entity) {
        if (!this.isPiloting() || !(entity instanceof TowerOfGrayEntity stand)
                || !(this.getSelf() instanceof Player player)) {
            return;
        }
        Vec3 forward = entity.getLookAngle();
        forward = new Vec3(forward.x, 0.0D, forward.z);
        if (forward.lengthSqr() < 0.04D) {
            double yaw = Math.toRadians(entity.getYRot());
            forward = new Vec3(-Math.sin(yaw), 0.0D, Math.cos(yaw));
        }
        forward = forward.normalize();
        Vec3 left = forward.cross(new Vec3(0.0D, -1.0D, 0.0D)).normalize();
        Vec3 movement = forward.scale(input.forwardImpulse).add(left.scale(input.leftImpulse));
        if (movement.lengthSqr() > 1.0D) {
            movement = movement.normalize();
        }
        double speed = switch (this.pilotSpeedLevel) {
            case 1 -> 0.22D;
            case 2 -> 0.32D;
            default -> 0.12D;
        };
        Vec3 velocity = movement.scale(speed);
        double vertical = stand.isFlightMode()
                ? (input.dashKeyDown ? 0.0D : input.jumping ? speed : input.shiftKeyDown ? -speed : 0.0D)
                : stand.getDeltaMovement().y;
        velocity = velocity.add(0.0D, vertical, 0.0D);
        GravityAPI.setWorldVelocity(entity, velocity);
        entity.hurtMarked = true;
    }

    @Override
    public void pilotInputAttack() {
        if (this.isPiloting()) {
            this.tryPower(PowerIndex.POWER_2, true);
            this.tryPowerPacket(PowerIndex.POWER_2);
        }
    }

    @Override
    public boolean setPowerGuard() {
        if (this.isPiloting()) {
            LivingEntity stand = this.getPilotingStand();
            if (stand != null) {
                Vec3 dodge = stand.getLookAngle().scale(-0.25D).add(0, 0.1D, 0);
                stand.setDeltaMovement(dodge);
                stand.hurtMarked = true;
                this.setActivePower(PowerIndex.GUARD);
                this.setAttackTimeDuring(0);
                return true;
            }
        }
        return super.setPowerGuard();
    }

    @Override
    public List<Byte> getSkinList() {
        return Arrays.asList(
                TowerOfGrayEntity.SKIN_ANIME,
                TowerOfGrayEntity.SKIN_MANGA,
                TowerOfGrayEntity.SKIN_GOLDEN_SCARAB,
                TowerOfGrayEntity.SKIN_COCKROACH,
                TowerOfGrayEntity.SKIN_GREEN,
                TowerOfGrayEntity.SKIN_FAMICOM
        );
    }

    @Override
    public Component getSkinName(byte skinId) {

        if (skinId == TowerOfGrayEntity.SKIN_ANIME) {
            return Component.literal("Anime");
        }

        if (skinId == TowerOfGrayEntity.SKIN_MANGA) {
            return Component.literal("Manga");
        }

        if (skinId == TowerOfGrayEntity.SKIN_GOLDEN_SCARAB) {
            return Component.literal("Golden");
        }

        if (skinId == TowerOfGrayEntity.SKIN_COCKROACH) {
            return Component.literal("Cockroach");
        }

        if (skinId == TowerOfGrayEntity.SKIN_GREEN) {
            return Component.literal("Emerald");
        }

        if (skinId == TowerOfGrayEntity.SKIN_FAMICOM) {
            return Component.literal("FAMICOM");
        }

        return Component.literal("Anime");
    }
}
