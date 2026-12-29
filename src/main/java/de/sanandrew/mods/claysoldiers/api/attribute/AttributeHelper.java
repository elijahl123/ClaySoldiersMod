/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.api.attribute;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

@SuppressWarnings("unused")
public final class AttributeHelper
{
    private AttributeHelper() { }

    public static void tryApplyAttackDmgModifier(PathfinderMob entity, AttributeModifier modifier) {
        tryApplyModifier(entity, Attributes.ATTACK_DAMAGE, modifier);
    }

    public static void tryApplyAttackDmgModifier(PathfinderMob entity, AttributeModifierRnd modifier) {
        tryApplyModifier(entity, Attributes.ATTACK_DAMAGE, modifier);
    }

    public static void tryRemoveAttackDmgModifier(PathfinderMob entity, AttributeModifier modifier) {
        tryRemoveModifier(entity, Attributes.ATTACK_DAMAGE, modifier.id());
    }

    public static void tryRemoveAttackDmgModifier(PathfinderMob entity, AttributeModifierRnd modifier) {
        tryRemoveModifier(entity, Attributes.ATTACK_DAMAGE, modifier.id());
    }

    public static void tryApplyKnockbackResModifier(PathfinderMob entity, AttributeModifier modifier) {
        tryApplyModifier(entity, CsmMobAttributes.KB_RESISTANCE, modifier);
    }

    public static void tryApplyKnockbackResModifier(PathfinderMob entity, AttributeModifierRnd modifier) {
        tryApplyModifier(entity, CsmMobAttributes.KB_RESISTANCE, modifier);
    }

    public static void tryRemoveKnockbackResModifier(PathfinderMob entity, AttributeModifier modifier) {
        tryRemoveModifier(entity, CsmMobAttributes.KB_RESISTANCE, modifier.id());
    }

    public static void tryRemoveKnockbackResModifier(PathfinderMob entity, AttributeModifierRnd modifier) {
        tryRemoveModifier(entity, CsmMobAttributes.KB_RESISTANCE, modifier.id());
    }

    public static void tryApplyMoveDirectionModifier(PathfinderMob entity, AttributeModifier modifier) {
        tryApplyModifier(entity, CsmMobAttributes.MV_FWDIRECTION, modifier);
    }

    public static void tryApplyMoveDirectionModifier(PathfinderMob entity, AttributeModifierRnd modifier) {
        tryApplyModifier(entity, CsmMobAttributes.MV_FWDIRECTION, modifier);
    }

    public static void tryRemoveMoveDirectionModifier(PathfinderMob entity, AttributeModifier modifier) {
        tryRemoveModifier(entity, CsmMobAttributes.MV_FWDIRECTION, modifier.id());
    }

    public static void tryRemoveMoveDirectionModifier(PathfinderMob entity, AttributeModifierRnd modifier) {
        tryRemoveModifier(entity, CsmMobAttributes.MV_FWDIRECTION, modifier.id());
    }

    public static void tryApplyMoveSpeedModifier(PathfinderMob entity, AttributeModifier modifier) {
        tryApplyModifier(entity, Attributes.MOVEMENT_SPEED, modifier);
    }

    public static void tryApplyMoveSpeedModifier(PathfinderMob entity, AttributeModifierRnd modifier) {
        tryApplyModifier(entity, Attributes.MOVEMENT_SPEED, modifier);
    }

    public static void tryRemoveMoveSpeedModifier(PathfinderMob entity, AttributeModifier modifier) {
        tryRemoveModifier(entity, Attributes.MOVEMENT_SPEED, modifier.id());
    }

    public static void tryRemoveMoveSpeedModifier(PathfinderMob entity, AttributeModifierRnd modifier) {
        tryRemoveModifier(entity, Attributes.MOVEMENT_SPEED, modifier.id());
    }

    public static void tryApplyMaxHealthModifier(PathfinderMob entity, AttributeModifier modifier) {
        tryApplyModifier(entity, Attributes.MAX_HEALTH, modifier);
    }

    public static void tryApplyMaxHealthModifier(PathfinderMob entity, AttributeModifierRnd modifier) {
        tryApplyModifier(entity, Attributes.MAX_HEALTH, modifier);
    }

    public static void tryRemoveMaxHealthModifier(PathfinderMob entity, AttributeModifier modifier) {
        tryRemoveModifier(entity, Attributes.MAX_HEALTH, modifier.id());
    }

    public static void tryRemoveMaxHealthModifier(PathfinderMob entity, AttributeModifierRnd modifier) {
        tryRemoveModifier(entity, Attributes.MAX_HEALTH, modifier.id());
    }

    public static void tryApplyFollowRangeModifier(PathfinderMob entity, AttributeModifier modifier) {
        tryApplyModifier(entity, Attributes.FOLLOW_RANGE, modifier);
    }

    public static void tryApplyFollowRangeModifier(PathfinderMob entity, AttributeModifierRnd modifier) {
        tryApplyModifier(entity, Attributes.FOLLOW_RANGE, modifier);
    }

    public static void tryRemoveFollowRangeModifier(PathfinderMob entity, AttributeModifier modifier) {
        tryRemoveModifier(entity, Attributes.FOLLOW_RANGE, modifier.id());
    }

    public static void tryRemoveFollowRangeModifier(PathfinderMob entity, AttributeModifierRnd modifier) {
        tryRemoveModifier(entity, Attributes.FOLLOW_RANGE, modifier.id());
    }

    public static void tryApplyModifier(PathfinderMob entity, Holder<Attribute> attribute, AttributeModifierRnd modifier) {
        tryApplyModifier(entity, attribute, modifier.roll(entity.getRandom()));
    }

    public static void tryApplyModifier(PathfinderMob entity, Holder<Attribute> attribute, AttributeModifier modifier) {
        AttributeInstance attribInst = entity.getAttribute(attribute);
        if( attribInst != null && !attribInst.hasModifier(modifier.id()) ) {
            attribInst.addPermanentModifier(modifier);
        }
    }

    public static void tryRemoveModifier(PathfinderMob entity, Holder<Attribute> attribute, Identifier modifierId) {
        AttributeInstance attribInst = entity.getAttribute(attribute);
        if( attribInst != null && attribInst.hasModifier(modifierId) ) {
            attribInst.removeModifier(modifierId);
        }
    }
}
