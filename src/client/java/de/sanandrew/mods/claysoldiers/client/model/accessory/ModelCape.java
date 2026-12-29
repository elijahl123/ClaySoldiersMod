/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.model.accessory;

import de.sanandrew.mods.claysoldiers.api.client.soldier.SoldierRenderState;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

public class ModelCape
        extends Model<SoldierRenderState>
{
    private final ModelPart cape;

    public ModelCape(ModelPart root) {
        super(root, RenderTypes::entityCutout);
        this.cape = root.getChild("cape");
    }

    @Override
    public void setupAnim(SoldierRenderState state) {
        super.setupAnim(state);

        this.cape.rotateBy(new Quaternionf().rotateX((6.0F + state.capeLean / 2.0F + state.capeFlap) * Mth.DEG_TO_RAD)
                                            .rotateZ(state.capeLean2 / 2.0F * Mth.DEG_TO_RAD)
                                            .rotateY((180.0F - state.capeLean2 / 2.0F) * Mth.DEG_TO_RAD));
    }
}
