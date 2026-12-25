package com.stevekung.fishnostuck.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.stevekung.fishnostuck.mixin.accessor.RandomStrollGoalAccessor;

import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.animal.dolphin.Dolphin;

@Mixin(Dolphin.class)
class MixinDolphin
{
    /**
     * MC-306840: Set {@code checkNoActionTime} to {@code false} to make dolphins keep swimming when no players are nearby
     */
    @ModifyExpressionValue(method = "registerGoals", at = @At(value = "NEW", target = "net/minecraft/world/entity/ai/goal/RandomSwimmingGoal"))
    private RandomSwimmingGoal fishnostuck$fixDolphinNoActionTime(RandomSwimmingGoal goal)
    {
        ((RandomStrollGoalAccessor) goal).fishnostuck$setCheckNoActionTime(false);
        return goal;
    }
}