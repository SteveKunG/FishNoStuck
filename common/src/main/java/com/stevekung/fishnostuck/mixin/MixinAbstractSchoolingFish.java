package com.stevekung.fishnostuck.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.fish.AbstractSchoolingFish;
import net.minecraft.world.entity.animal.fish.WaterAnimal;

@Mixin(AbstractSchoolingFish.class)
abstract class MixinAbstractSchoolingFish extends WaterAnimal
{
    @Shadow
    AbstractSchoolingFish leader;

    @Shadow
    abstract void stopFollowing();

    MixinAbstractSchoolingFish()
    {
        super(null, null);
    }

    /**
     * Decreased {@code schoolSize} from {@code leader} if this fish (follower) is removed for any reason (killed, despawned, picked up, unloaded or changed dimension).
     */
    @Override
    public void onRemoval(Entity.RemovalReason reason)
    {
        this.stopFollowing();
        super.onRemoval(reason);
    }

    /**
     * The goal can still be stopped after this fish has already left its leader in {@code onRemoval}, vanilla would crash with a null leader.
     */
    @Inject(method = "stopFollowing", cancellable = true, at = @At("HEAD"))
    private void fishnostuck$checkLeaderNotNull(CallbackInfo info)
    {
        if (this.leader == null)
        {
            info.cancel();
        }
    }
}