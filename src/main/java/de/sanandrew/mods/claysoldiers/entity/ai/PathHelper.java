/* ******************************************************************************************************************
 * Authors:   SanAndreasP
 * Copyright: SanAndreasP
 * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
 *                http://creativecommons.org/licenses/by-nc-sa/4.0/
 *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.entity.ai;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.phys.Vec3;

public final class PathHelper
{
    private static final int MAX_TICK_MOTIONLESS = 100;

    private final Mob entity;
    private final GoalSelector goals;

    private int lastMotionTickstamp = 0;

    public PathHelper(Mob entity, GoalSelector goals) {
        this.entity = entity;
        this.goals = goals;
    }

    public void update() {
        Vec3 motion = this.entity.getDeltaMovement();
        double motionSum = motion.x + motion.z;
        if( motionSum > 0.01D || motionSum < -0.01D ) {
            this.lastMotionTickstamp = this.entity.tickCount;
        } else if( this.entity.tickCount - this.lastMotionTickstamp > MAX_TICK_MOTIONLESS ) {
            this.entity.getNavigation().stop();
            this.goals.getAvailableGoals().stream().map(WrappedGoal::getGoal).filter(goal -> goal instanceof RandomStrollGoal).findFirst().ifPresent(wanderGoal -> {
                if( wanderGoal.canUse() ) {
                    wanderGoal.start();
                }
            });
        }
    }
}
