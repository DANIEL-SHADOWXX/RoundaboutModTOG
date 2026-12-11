package net.hydra.jojomod.item;

import net.hydra.jojomod.access.ITongueEntity;
import net.hydra.jojomod.event.index.FateTypes;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class TowerOfGrayTongueItem extends Item {
    public TowerOfGrayTongueItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide && entity instanceof Player player && FateTypes.isVampire(player)) {
            player.getFoodData().eat(4, 0.0F);
        }
        return result;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target,
                                                   InteractionHand hand) {
        ITongueEntity tongueTarget = (ITongueEntity) target;
        boolean wolfCanEat = target instanceof Wolf wolf
                && (!wolf.isTame() || wolf.getHealth() < wolf.getMaxHealth());
        if (tongueTarget.roundabout$hasTongue() && !wolfCanEat) {
            return InteractionResult.PASS;
        }
        if (player.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }

        if (!tongueTarget.roundabout$hasTongue()) {
            tongueTarget.roundabout$restoreTongue();
        }
        if (target instanceof Wolf wolf) {
            if (wolf.isTame()) {
                wolf.heal(2.0F);
            } else if (wolf.getRandom().nextInt(3) == 0) {
                wolf.tame(player);
                wolf.setOrderedToSit(true);
                wolf.level().broadcastEntityEvent(wolf, (byte) 7);
            } else {
                wolf.level().broadcastEntityEvent(wolf, (byte) 6);
            }
        }
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResult.CONSUME;
    }
}