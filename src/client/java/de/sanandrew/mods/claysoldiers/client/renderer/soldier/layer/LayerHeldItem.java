/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.renderer.soldier.layer;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.api.client.soldier.ISoldierRender;
import de.sanandrew.mods.claysoldiers.api.client.soldier.SoldierRenderState;
import de.sanandrew.mods.claysoldiers.api.client.soldier.WornItem;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgradeType;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgradeInst;
import de.sanandrew.mods.claysoldiers.item.EnumShieldTypes;
import de.sanandrew.mods.claysoldiers.item.ItemRegistry;
import de.sanandrew.mods.claysoldiers.registry.effect.Effects;
import de.sanandrew.mods.claysoldiers.registry.upgrade.Upgrades;
import de.sanandrew.mods.claysoldiers.util.MiscUtils;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

public class LayerHeldItem
        extends SoldierLayer
{
    private static final boolean H_AS_EG_G = MiscUtils.RNG.randomInt(1_000_000) == 0;

    private final WornItem shearBlade;
    private final WornItem shearBladePrism;
    private final WornItem gravel;
    private final WornItem snow;
    private final WornItem magma;
    private final WornItem emeraldBlock;
    private final WornItem quartz;
    private final WornItem shield;
    private final WornItem shieldStudded;
    private final WornItem stick;
    private final WornItem arrow;
    private final WornItem blazeRod;
    private final WornItem speckledMelon;
    private final WornItem bone;
    private final WornItem redMushroom;
    private final WornItem stone;
    private final WornItem wood;
    private final WornItem redstoneBlock;
    private final WornItem slimeBlock;
    private final WornItem rabbitFoot;
    private final WornItem bricks;
    private final WornItem sugarCane;
    private final WornItem coalBlock;

    public LayerHeldItem(ISoldierRender renderer) {
        super(renderer);

        this.shearBlade = item(renderer, ItemRegistry.SHEAR_BLADE);
        this.shearBladePrism = renderer.createWornItem(() -> {
            ItemStack stack = new ItemStack(ItemRegistry.SHEAR_BLADE);
            stack.set(DataComponents.ITEM_MODEL, CsmConstants.id("shear_blade_prism"));
            return stack;
        });
        this.gravel = item(renderer, Items.GRAVEL);
        this.snow = item(renderer, Items.SNOW_BLOCK);
        this.magma = item(renderer, Items.MAGMA_BLOCK);
        this.emeraldBlock = item(renderer, Items.EMERALD_BLOCK);
        this.quartz = item(renderer, Items.NETHER_QUARTZ_ORE);
        this.shield = renderer.createWornItem((H_AS_EG_G ? EnumShieldTypes.SHIELD_EEGG : EnumShieldTypes.SHIELD_NRM)::createStack);
        this.shieldStudded = renderer.createWornItem((H_AS_EG_G ? EnumShieldTypes.SHIELD_EEGG_STUD : EnumShieldTypes.SHIELD_STUD)::createStack);
        this.stick = item(renderer, Items.STICK);
        this.arrow = item(renderer, Items.ARROW);
        this.blazeRod = item(renderer, Items.BLAZE_ROD);
        this.speckledMelon = item(renderer, Items.GLISTERING_MELON_SLICE);
        this.bone = item(renderer, Items.BONE);
        this.redMushroom = item(renderer, Items.RED_MUSHROOM_BLOCK);
        this.stone = item(renderer, Items.STONE);
        this.wood = item(renderer, Items.OAK_PLANKS);
        this.redstoneBlock = item(renderer, Items.REDSTONE_BLOCK);
        this.slimeBlock = item(renderer, Items.SLIME_BLOCK);
        this.rabbitFoot = item(renderer, Items.RABBIT_FOOT);
        this.bricks = item(renderer, Items.BRICKS);
        this.sugarCane = item(renderer, Items.SUGAR_CANE);
        this.coalBlock = item(renderer, Items.COAL_BLOCK);
    }

    private static WornItem item(ISoldierRender renderer, Item item) {
        return renderer.createWornItem(() -> new ItemStack(item));
    }

    @Override
    void submit(ISoldier<?> soldier, SoldierRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
        for( HumanoidArm side : HumanoidArm.values() ) {
            boolean isLeft = side == HumanoidArm.LEFT;

            poseStack.pushPose();
            this.getParentModel().translateToHand(state, side, poseStack);
            transformToLimb(poseStack, isLeft);
            if( side == state.mainArm ) {
                this.submitMainHand(soldier, state, poseStack, collector);
            } else {
                this.submitOffHand(soldier, state, poseStack, collector);
            }
            poseStack.popPose();

            poseStack.pushPose();
            (isLeft ? this.getParentModel().leftLeg : this.getParentModel().rightLeg).translateAndRotate(poseStack);
            transformToLimb(poseStack, isLeft);
            this.submitFoot(soldier, isLeft, state, poseStack, collector);
            poseStack.popPose();
        }
    }

    private static void transformToLimb(PoseStack poseStack, boolean isLeft) {
        poseStack.rotateDegrees(Axis.XP, -90.0F);
        poseStack.rotateDegrees(Axis.YP, 180.0F);
        poseStack.translate((isLeft ? -1.0F : 1.0F) / 16.0F, 0.125F, -0.5F);
    }

    private void submitFoot(ISoldier<?> soldier, boolean isLeft, SoldierRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
        double shift = isLeft ? 0.05D : -0.05D;

        if( soldier.hasUpgrade(Upgrades.MC_RABBITFOOT, EnumUpgradeType.MISC) ) {
            this.rabbitFoot.submit(state, poseStack, collector, 0.0D, -0.05D, 0.0D, 0.0F, 90.0F, -120.0F, 0.75F);
        }
        if( soldier.hasEffect(Effects.STICKING_SLIMEBALL) ) {
            this.slimeBlock.submit(state, poseStack, collector, shift, -0.12D, -0.15D, 0.0F, 0.0F, 0.0F, 0.55F);
        }
        if( soldier.hasUpgrade(Upgrades.CR_BRICK, EnumUpgradeType.CORE) ) {
            this.bricks.submit(state, poseStack, collector, shift, -0.12D, -0.15D, 0.0F, 0.0F, 0.0F, 0.55F);
        }
    }

    private void submitMainHand(ISoldier<?> soldier, SoldierRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
        if( soldier.hasUpgrade(Upgrades.EM_COAL, EnumUpgradeType.ENHANCEMENT) ) {
            this.coalBlock.submit(state, poseStack, collector, 0.0D, -0.12D, 0.25D, 0.0F, 0.0F, 0.0F, 0.549F);
        }
        if( soldier.hasUpgrade(Upgrades.MC_REDMUSHROOM, EnumUpgradeType.MISC) ) {
            this.redMushroom.submit(state, poseStack, collector, 0.0D, -0.12D, 0.2D, 0.0F, 0.0F, 0.0F, 0.55F);
        }
        if( soldier.hasUpgrade(Upgrades.MC_REDSTONE, EnumUpgradeType.MISC) ) {
            this.redstoneBlock.submit(state, poseStack, collector, 0.0D, -0.12D, 0.15D, 0.0F, 0.0F, 0.0F, 0.551F);
        }
        if( soldier.hasUpgrade(Upgrades.MC_SLIMEBALL, EnumUpgradeType.MISC) ) {
            this.slimeBlock.submit(state, poseStack, collector, 0.0D, -0.12D, 0.1D, 0.0F, 0.0F, 0.0F, 0.552F);
        }
        ISoldierUpgradeInst button = soldier.getUpgradeInstance(Upgrades.MC_BUTTON, EnumUpgradeType.MISC);
        if( button != null ) {
            WornItem block = button.getNbtData().getBooleanOr("isStone", false) ? this.stone : this.wood;
            block.submit(state, poseStack, collector, 0.0D, -0.12D, 0.0D, 0.0F, 0.0F, 0.0F, 0.553F);
        }

        if( soldier.hasUpgrade(Upgrades.MH_STICK, EnumUpgradeType.MAIN_HAND) ) {
            if( soldier.hasUpgrade(Upgrades.EM_FLINT, EnumUpgradeType.ENHANCEMENT) ) {
                this.arrow.submit(state, poseStack, collector, 0.0D, 0.2D, 0.1D, 0.0F, 90.0F, 135.0F, 0.75F);
            } else {
                this.stick.submit(state, poseStack, collector, 0.0D, 0.2D, 0.1D, 0.0F, 90.0F, -45.0F, 0.75F);
            }
        } else if( soldier.hasUpgrade(Upgrades.MH_BLAZEROD, EnumUpgradeType.MAIN_HAND) ) {
            this.blazeRod.submit(state, poseStack, collector, 0.0D, 0.2D, 0.1D, 0.0F, 90.0F, -45.0F, 0.75F);
        } else if( soldier.hasUpgrade(Upgrades.MOH_SHEARBLADE, EnumUpgradeType.MAIN_HAND) ) {
            this.getShearBlade(soldier).submit(state, poseStack, collector, 0.0D, 0.2D, 0.1D, 0.0F, 90.0F, 135.0F, 0.75F);
        } else if( soldier.hasUpgrade(Upgrades.MH_SPECKLEDMELON, EnumUpgradeType.MAIN_HAND) ) {
            this.speckledMelon.submit(state, poseStack, collector, 0.0D, 0.2D, 0.1D, 0.0F, 90.0F, -90.0F, 0.75F);
        } else if( soldier.hasUpgrade(Upgrades.MH_BONE, EnumUpgradeType.MAIN_HAND) ) {
            this.bone.submit(state, poseStack, collector, 0.0D, 0.2D, 0.1D, 0.0F, 90.0F, -45.0F, 0.75F);
        }
    }

    private void submitOffHand(ISoldier<?> soldier, SoldierRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
        if( soldier.hasUpgrade(Upgrades.EM_SUGARCANE, EnumUpgradeType.ENHANCEMENT) ) {
            this.sugarCane.submit(state, poseStack, collector, 0.0D, 0.1D, 0.05D, -35.0F, 0.0F, 135.0F, 0.5F);
        }

        if( soldier.hasUpgrade(Upgrades.EM_IRONBLOCK, EnumUpgradeType.ENHANCEMENT) ) {
            this.shieldStudded.submit(state, poseStack, collector, 0.0D, 0.2D, 0.0D, 90.0F, 0.0F, 0.0F, 0.75F);
        } else if( soldier.hasUpgrade(Upgrades.MOH_SHEARBLADE, EnumUpgradeType.OFF_HAND) ) {
            this.getShearBlade(soldier).submit(state, poseStack, collector, 0.0D, 0.2D, 0.0D, 0.0F, 90.0F, 135.0F, 0.75F);
        } else if( soldier.hasUpgrade(Upgrades.OH_BOWL, EnumUpgradeType.OFF_HAND) ) {
            this.shield.submit(state, poseStack, collector, 0.0D, 0.02D, 0.0D, 90.0F, 0.0F, 0.0F, 0.75F);
        } else {
            WornItem block = this.getThrownBlock(soldier);
            if( block != null ) {
                block.submit(state, poseStack, collector, 0.0D, -0.125D, -0.05D, 0.0F, 0.0F, 0.0F, 0.6F);
            }
        }
    }

    private WornItem getShearBlade(ISoldier<?> soldier) {
        return soldier.hasUpgrade(Upgrades.EM_PRISMARINESHARD, EnumUpgradeType.ENHANCEMENT) ? this.shearBladePrism : this.shearBlade;
    }

    @Nullable
    private WornItem getThrownBlock(ISoldier<?> soldier) {
        if( soldier.hasUpgrade(Upgrades.OH_GRAVEL, EnumUpgradeType.OFF_HAND) ) {
            return this.gravel;
        } else if( soldier.hasUpgrade(Upgrades.OH_SNOW, EnumUpgradeType.OFF_HAND) ) {
            return this.snow;
        } else if( soldier.hasUpgrade(Upgrades.OH_FIRECHARGE, EnumUpgradeType.OFF_HAND) ) {
            return this.magma;
        } else if( soldier.hasUpgrade(Upgrades.OH_EMERALD, EnumUpgradeType.OFF_HAND) ) {
            return this.emeraldBlock;
        } else if( soldier.hasUpgrade(Upgrades.OH_QUARTZ, EnumUpgradeType.OFF_HAND) ) {
            return this.quartz;
        }

        return null;
    }
}
