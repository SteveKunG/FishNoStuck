package com.stevekung.fishnostuck.mixin.accessor;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.world.entity.ai.goal.RandomStrollGoal;

@Mixin(RandomStrollGoal.class)
public interface RandomStrollGoalAccessor
{
    @Accessor("checkNoActionTime")
    @Mutable
    void fishnostuck$setCheckNoActionTime(boolean checkNoActionTime);
}