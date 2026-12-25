package com.stevekung.fishnostuck.mixin.accessor;

import net.minecraft.world.entity.animal.fish.AbstractSchoolingFish;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractSchoolingFish.class)
public interface AbstractSchoolingFishAccessor
{
    @Accessor("schoolSize")
    int fishnostuck$getSchoolSize();

    @Accessor("leader")
    AbstractSchoolingFish fishnostuck$getLeader();
}