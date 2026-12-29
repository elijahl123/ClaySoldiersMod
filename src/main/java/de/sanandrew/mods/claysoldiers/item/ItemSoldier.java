/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.item;

import de.sanandrew.mods.claysoldiers.api.doll.ItemDoll;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.ITeam;
import de.sanandrew.mods.claysoldiers.config.CsmConfig;
import de.sanandrew.mods.claysoldiers.entity.soldier.EntityClaySoldier;
import de.sanandrew.mods.claysoldiers.registry.team.TeamRegistry;
import de.sanandrew.mods.claysoldiers.registry.team.Teams;
import de.sanandrew.mods.claysoldiers.util.CsmSounds;
import de.sanandrew.mods.claysoldiers.util.UuidUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;

public class ItemSoldier
        extends ItemDoll<EntityClaySoldier, ITeam>
{
    public ItemSoldier(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        Direction facing = context.getClickedFace();

        if( CsmConfig.Recipes.enableCauldronSoldierWash && player != null && (state.is(Blocks.CAULDRON) || state.is(Blocks.WATER_CAULDRON))
            && player.mayUseItemAt(pos.relative(facing), facing, stack) )
        {
            if( state.is(Blocks.WATER_CAULDRON) && !player.isShiftKeyDown() && !UuidUtils.areUuidsEqual(this.getType(stack).getId(), Teams.SOLDIER_CLAY) ) {
                if( !level.isClientSide() ) {
                    player.setItemInHand(context.getHand(), TeamRegistry.INSTANCE.setTeam(stack.copy(), Teams.SOLDIER_CLAY));
                    player.awardStat(Stats.USE_CAULDRON);
                    LayeredCauldronBlock.lowerFillLevel(state, level, pos);
                    level.playSound(null, pos, SoundEvents.BOAT_PADDLE_WATER, SoundSource.NEUTRAL, 1.0F, 1.0F);
                }

                return InteractionResult.SUCCESS;
            }

            return InteractionResult.FAIL;
        }

        return super.useOn(context);
    }

    @Override
    public ITeam[] getTypes() {
        return TeamRegistry.INSTANCE.getTeams().toArray(new ITeam[0]);
    }

    @Override
    public ItemStack getTypeStack(ITeam type) {
        return TeamRegistry.INSTANCE.getNewTeamStack(1, type);
    }

    @Override
    public ITeam getType(ItemStack stack) {
        return TeamRegistry.INSTANCE.getTeam(stack);
    }

    @Override
    public EntityClaySoldier createEntity(Level level, ITeam type, ItemStack newDollStack) {
        return new EntityClaySoldier(level, type, newDollStack);
    }

    @Override
    public SoundEvent getPlacementSound() {
        return CsmSounds.GRAVEL_BREAK;
    }

    @Override
    public boolean canBeResurrected(ItemStack stack, ISoldier<?> soldier) {
        return TeamRegistry.INSTANCE.getTeam(stack).getId().equals(soldier.getSoldierTeam().getId());
    }
}
