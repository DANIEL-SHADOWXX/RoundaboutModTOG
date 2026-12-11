
package net.hydra.jojomod.client.models.stand;
import net.hydra.jojomod.client.models.stand.animations.TowerOfGrayAnimations;
import net.hydra.jojomod.entity.stand.TowerOfGrayEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

public class TowerOfGrayModel<T extends TowerOfGrayEntity> extends StandModel<T> {
    public TowerOfGrayModel(ModelPart root) {
        this.stand = root.getChild("stand");

        ModelPart stand2 = this.stand.getChild("stand2");

        this.head = stand2.getChild("head");
        this.body = stand2.getChild("body");


    }
    public static LayerDefinition getTexturedModelData() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition stand = partdefinition.addOrReplaceChild(
                "stand",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 22.5F, -0.5F)
        );

        PartDefinition stand2 = stand.addOrReplaceChild(
                "stand2",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 1.5F, -0.5F)
        );

        PartDefinition head = stand2.addOrReplaceChild(
                "head",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, -1.5F, -2.0F)
        );

        PartDefinition head2 = head.addOrReplaceChild(
                "head2",
                CubeListBuilder.create()
                        .texOffs(24, 4)
                        .addBox(-2.5F, -1.5F, -3.0F, 5.0F, 3.0F, 3.0F,
                                new CubeDeformation(0.01F)),
                PartPose.offset(0.0F, 0.0F, 0.0F)
        );

        PartDefinition needle1 = head2.addOrReplaceChild(
                "needle1",
                CubeListBuilder.create()
                        .texOffs(59, 26)
                        .addBox(-0.5F, 0.0F, -3.0F, 1.0F, 0.0F, 3.0F,
                                new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 1.0F, -3.0F)
        );

        PartDefinition needle2 = needle1.addOrReplaceChild(
                "needle2",
                CubeListBuilder.create()
                        .texOffs(59, 26)
                        .addBox(-0.5F, 0.0F, -3.0F, 1.0F, 0.0F, 3.0F,
                                new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, -3.0F)
        );

        PartDefinition needle3 = needle2.addOrReplaceChild(
                "needle3",
                CubeListBuilder.create()
                        .texOffs(59, 26)
                        .addBox(-0.5F, 0.0F, -3.0F, 1.0F, 0.0F, 3.0F,
                                new CubeDeformation(0.0F))
                        .texOffs(60, 32)
                        .addBox(-0.5F, -0.5F, -4.0F, 1.0F, 1.0F, 1.0F,
                                new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, -3.0F)
        );

        head2.addOrReplaceChild(
                "right_mandible",
                CubeListBuilder.create()
                        .texOffs(38, 0)
                        .addBox(-1.0F, -0.5F, -4.5F, 2.0F, 1.0F, 5.0F,
                                new CubeDeformation(0.0F)),
                PartPose.offset(-2.5F, 1.0F, -3.0F)
        );

        head2.addOrReplaceChild(
                "left_mandible",
                CubeListBuilder.create()
                        .texOffs(38, 0)
                        .mirror()
                        .addBox(-1.0F, -0.5F, -4.5F, 2.0F, 1.0F, 5.0F,
                                new CubeDeformation(0.0F))
                        .mirror(false),
                PartPose.offset(2.5F, 1.0F, -3.0F)
        );

        PartDefinition body = stand2.addOrReplaceChild(
                "body",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, -2.0F)
        );

        PartDefinition body2 = body.addOrReplaceChild(
                "body2",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F)
        );

        body2.addOrReplaceChild(
                "body_only",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-2.5F, -1.0F, -3.5F, 5.0F, 3.0F, 7.0F,
                                new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -2.0F, 3.5F)
        );

        PartDefinition wings = body2.addOrReplaceChild(
                "wings",
                CubeListBuilder.create(),
                PartPose.offset(1.0F, -3.0F, 2.0F)
        );

        PartDefinition rightCover = wings.addOrReplaceChild(
                "right_cover",
                CubeListBuilder.create()
                        .texOffs(20, 11)
                        .addBox(-1.5F, 0.0F, 0.0F, 3.0F, 3.0F, 7.0F,
                                new CubeDeformation(0.01F)),
                PartPose.offset(-2.0F, 0.0F, 0.0F)
        );

        rightCover.addOrReplaceChild(
                "right_wing",
                CubeListBuilder.create()
                        .texOffs(26, 29)
                        .mirror()
                        .addBox(0.0F, -1.5F, 0.0F, 0.0F, 3.0F, 7.0F,
                                new CubeDeformation(0.0F))
                        .mirror(false),
                PartPose.offset(-1.9F, 1.5F, -2.0F)
        );

        PartDefinition leftCover = wings.addOrReplaceChild(
                "left_cover",
                CubeListBuilder.create()
                        .texOffs(0, 11)
                        .addBox(-1.5F, 0.0F, 0.0F, 3.0F, 3.0F, 7.0F,
                                new CubeDeformation(0.01F)),
                PartPose.offset(0.0F, 0.0F, 0.0F)
        );

        leftCover.addOrReplaceChild(
                "left_wing",
                CubeListBuilder.create()
                        .texOffs(26, 29)
                        .addBox(0.0F, -1.5F, 0.0F, 0.0F, 3.0F, 7.0F,
                                new CubeDeformation(0.0F)),
                PartPose.offset(1.9F, 1.5F, -2.0F)
        );

        PartDefinition rightLegs = body2.addOrReplaceChild(
                "right_legs",
                CubeListBuilder.create(),
                PartPose.offset(-2.5F, -1.0F, 3.5F)
        );

        PartDefinition rightLeg = rightLegs.addOrReplaceChild(
                "right_leg",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F)
        );

        rightLeg.addOrReplaceChild(
                "right_legs_r1",
                CubeListBuilder.create()
                        .texOffs(24, 21)
                        .addBox(-4.0F, 0.0F, -1.5F, 4.0F, 0.0F, 5.0F,
                                new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F,
                        0.0F, 0.0F, -0.2618F)
        );

        PartDefinition rightLeg2 = rightLegs.addOrReplaceChild(
                "right_leg2",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, -2.0F)
        );

        rightLeg2.addOrReplaceChild(
                "right_leg2_r1",
                CubeListBuilder.create()
                        .texOffs(27, 28)
                        .addBox(-4.0F, -0.01F, -1.5F, 4.0F, 0.0F, 2.0F,
                                new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F,
                        0.0F, 0.0F, -0.2618F)
        );

        PartDefinition leftLegs = body2.addOrReplaceChild(
                "left_legs",
                CubeListBuilder.create(),
                PartPose.offset(2.5F, -1.0F, 3.5F)
        );

        PartDefinition leftLeg = leftLegs.addOrReplaceChild(
                "left_leg",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F)
        );

        leftLeg.addOrReplaceChild(
                "left_legs_r1",
                CubeListBuilder.create()
                        .texOffs(2, 21)
                        .addBox(0.0F, 0.0F, -1.5F, 4.0F, 0.0F, 5.0F,
                                new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F,
                        0.0F, 0.0F, 0.2618F)
        );

        PartDefinition leftLeg2 = leftLegs.addOrReplaceChild(
                "left_leg2",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, -2.0F)
        );

        leftLeg2.addOrReplaceChild(
                "left_leg2_r1",
                CubeListBuilder.create()
                        .texOffs(5, 28)
                        .addBox(0.0F, -0.01F, -1.5F, 4.0F, 0.0F, 2.0F,
                                new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F,
                        0.0F, 0.0F, 0.2618F)
        );

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(T pEntity, float pLimbSwing,
                          float pLimbSwingAmount, float pAgeInTicks,
                          float pNetHeadYaw, float pHeadPitch) {

        super.setupAnim(pEntity, pLimbSwing, pLimbSwingAmount,
                pAgeInTicks, pNetHeadYaw, pHeadPitch);

        this.defaultModifiers(pEntity);
        if (pEntity.isRemoteControlled() || pEntity.getUser() != null && !pEntity.getUser().onGround()) {
            this.setHeadRotations(0.0F, 0.0F);
            this.setBodyRotations(0.0F, 0.0F);
        }
        this.animate(pEntity.towerFlightPose, TowerOfGrayAnimations.FLIGHT_POSE, pAgeInTicks, 1f);
        this.animate(pEntity.towerPose, TowerOfGrayAnimations.POSE, pAgeInTicks, 1f);
        this.animate(pEntity.towerIdle, TowerOfGrayAnimations.IDLE, pAgeInTicks, 1f);
        this.animate(pEntity.towerIdleRight, TowerOfGrayAnimations.IDLE_RIGHT, pAgeInTicks, 1f);
        this.animate(pEntity.towerIdleLeft, TowerOfGrayAnimations.IDLE_LEFT, pAgeInTicks, 1f);

        this.animate(pEntity.towerForward, TowerOfGrayAnimations.FORWARD, pAgeInTicks, 1f);
        this.animate(pEntity.towerForwardRight, TowerOfGrayAnimations.FORWARD_RIGHT, pAgeInTicks, 1f);
        this.animate(pEntity.towerForwardLeft, TowerOfGrayAnimations.FORWARD_LEFT, pAgeInTicks, 1f);

        this.animate(pEntity.towerBackwards, TowerOfGrayAnimations.BACKWARDS, pAgeInTicks, 1f);
        this.animate(pEntity.towerBackwardsRight, TowerOfGrayAnimations.BACKWARDS_RIGHT, pAgeInTicks, 1f);
        this.animate(pEntity.towerBackwardsLeft, TowerOfGrayAnimations.BACKWARDS_LEFT, pAgeInTicks, 1f);

        this.animate(pEntity.towerWalk, TowerOfGrayAnimations.WALK, pAgeInTicks, 1f);
        this.animate(pEntity.towerNeedleOff, TowerOfGrayAnimations.NEEDLE_OFF, pAgeInTicks, 1f);

        this.animate(pEntity.towerAttack1, TowerOfGrayAnimations.ATTACK1, pAgeInTicks, 1f);
        this.animate(pEntity.towerAttack2, TowerOfGrayAnimations.ATTACK2, pAgeInTicks, 1f);
    }


    @Override
    public ModelPart root() {
        return this.stand;
    }
}
