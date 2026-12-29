/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.util;

import de.sanandrew.mods.claysoldiers.client.gui.lexicon.GuiLexicon;
import de.sanandrew.mods.claysoldiers.client.particle.ParticleHandler;
import de.sanandrew.mods.claysoldiers.util.CommonProxy;
import de.sanandrew.mods.claysoldiers.util.EnumParticle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ClientProxy
        extends CommonProxy
{
    @Override
    protected void spawnClientParticle(EnumParticle particle, Level level, double x, double y, double z, ItemStack stack) {
        if( level instanceof ClientLevel clientLevel ) {
            ParticleHandler.spawn(particle, clientLevel, x, y, z, stack);
        }
    }

    @Override
    public void openLexicon() {
        Minecraft.getInstance().gui.setScreen(new GuiLexicon());
    }
}
