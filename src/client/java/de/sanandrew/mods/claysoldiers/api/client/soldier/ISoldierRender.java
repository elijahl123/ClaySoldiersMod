/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.api.client.soldier;

import de.sanandrew.mods.claysoldiers.api.client.ISoldierRenderHook;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

/**
 * The renderer for soldiers.
 */
public interface ISoldierRender
        extends RenderLayerParent<SoldierRenderState, HumanoidModel<SoldierRenderState>>
{
    boolean addRenderHook(ISoldierRenderHook renderer);

    boolean addRenderLayer(RenderLayer<SoldierRenderState, HumanoidModel<SoldierRenderState>> layer);

    /**
     * Creates a model which is animated like the soldier.
     *
     * @param layer the location of the model layer. Its root needs to have all the parts of a {@link HumanoidModel}, but these can be empty.
     */
    HumanoidModel<SoldierRenderState> createSoldierModel(ModelLayerLocation layer);

    /**
     * Creates an item that can be rendered on a soldier.
     *
     * @param stack creates the rendered stack. It is called when the item is rendered for the first time.
     */
    WornItem createWornItem(Supplier<ItemStack> stack);

    /**
     * @return the set of all entity models
     */
    EntityModelSet getModelSet();
}
