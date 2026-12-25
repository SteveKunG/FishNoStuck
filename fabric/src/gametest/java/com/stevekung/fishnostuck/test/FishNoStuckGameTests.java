package com.stevekung.fishnostuck.test;

import java.util.function.Consumer;

import com.stevekung.fishnostuck.mixin.accessor.AbstractSchoolingFishAccessor;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.FollowFlockLeaderGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.animal.fish.AbstractSchoolingFish;

public class FishNoStuckGameTests
{
    @GameTest
    public void despawnedFollowerLeavesSchool(GameTestHelper helper)
    {
        assertLeavesSchool(helper, Entity::discard);
    }

    @GameTest
    public void unloadedFollowerLeavesSchool(GameTestHelper helper)
    {
        assertLeavesSchool(helper, fish -> fish.setRemoved(Entity.RemovalReason.UNLOADED_TO_CHUNK));
    }

    @GameTest
    public void killedFollowerLeavesSchool(GameTestHelper helper)
    {
        var leader = spawnFish(helper, EntityTypes.COD, 2);
        var follower = spawnFish(helper, EntityTypes.COD, 4);
        follower.startFollowing(leader);
        follower.kill(helper.getLevel());

        helper.succeedWhen(() ->
        {
            helper.assertTrue(follower.isRemoved(), "Follower should be removed");
            helper.assertValueEqual(schoolSize(leader), 1, "school size");
        });
    }

    @GameTest
    public void leaderNeverBecomesFollower(GameTestHelper helper)
    {
        var leader1 = spawnFish(helper, EntityTypes.SALMON, 1);
        var leader2 = spawnFish(helper, EntityTypes.SALMON, 2);
        spawnFish(helper, EntityTypes.SALMON, 3).startFollowing(leader1);
        spawnFish(helper, EntityTypes.SALMON, 4).startFollowing(leader2);

        var fish = spawnFish(helper, EntityTypes.SALMON, 5);
        var goal = new FollowFlockLeaderGoal(fish);

        // The goal only searches for a school after its start delay has passed
        for (var i = 0; i < 400 && !fish.isFollower(); i++)
        {
            goal.canUse();
        }

        helper.assertTrue(fish.isFollower(), "Fish without a school should join one");
        helper.assertFalse(leader1.isFollower(), "First leader should not be a follower");
        helper.assertFalse(leader2.isFollower(), "Second leader should not be a follower");
        helper.succeed();
    }

    @GameTest
    public void fishKeepSwimmingWithoutPlayers(GameTestHelper helper)
    {
        assertIgnoresNoActionTime(helper, EntityTypes.PUFFERFISH);
    }

    @GameTest
    public void dolphinKeepSwimmingWithoutPlayers(GameTestHelper helper)
    {
        assertIgnoresNoActionTime(helper, EntityTypes.DOLPHIN);
    }

    private static void assertLeavesSchool(GameTestHelper helper, Consumer<AbstractSchoolingFish> removal)
    {
        var leader = spawnFish(helper, EntityTypes.TROPICAL_FISH, 2);
        var follower = spawnFish(helper, EntityTypes.TROPICAL_FISH, 4);
        follower.startFollowing(leader);
        helper.assertValueEqual(schoolSize(leader), 2, "school size before removal");

        removal.accept(follower);
        helper.assertValueEqual(schoolSize(leader), 1, "school size after removal");

        // The goal may still stop after the fish is removed, this must not crash or count twice
        follower.stopFollowing();
        helper.assertValueEqual(schoolSize(leader), 1, "school size after goal stopped");
        helper.succeed();
    }

    private static void assertIgnoresNoActionTime(GameTestHelper helper, EntityType<? extends Mob> type)
    {
        var mob = helper.spawn(type, 4, 2, 4);
        var goals = mob.getGoalSelector().getAvailableGoals().stream().map(WrappedGoal::getGoal).filter(RandomSwimmingGoal.class::isInstance).toList();
        helper.assertValueEqual(goals.size(), 1, "random swimming goals");

        try
        {
            var field = RandomStrollGoal.class.getDeclaredField("checkNoActionTime");
            field.setAccessible(true);
            helper.assertFalse(field.getBoolean(goals.getFirst()), "Swim goal should ignore no action time");
        }
        catch (ReflectiveOperationException e)
        {
            throw new IllegalStateException(e);
        }
        helper.succeed();
    }

    private static <T extends AbstractSchoolingFish> T spawnFish(GameTestHelper helper, EntityType<T> type, int x)
    {
        return helper.spawnWithNoFreeWill(type, x, 2, 4);
    }

    private static int schoolSize(AbstractSchoolingFish fish)
    {
        return ((AbstractSchoolingFishAccessor) fish).fishnostuck$getSchoolSize();
    }
}