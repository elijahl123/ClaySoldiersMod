/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.api;

import net.minecraft.resources.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class CsmConstants
{
    public static final String ID = "claysoldiers";
    public static final Logger LOG = LogManager.getLogger(ID);
    public static final String NAME = "Clay Soldiers Mod";

    /** The entrypoint key plugins use in their fabric.mod.json to register an {@link ICsmPlugin}. */
    public static final String PLUGIN_ENTRYPOINT = "claysoldiers";
    /** The entrypoint key plugins use in their fabric.mod.json to register an ICsmClientPlugin. */
    public static final String CLIENT_PLUGIN_ENTRYPOINT = "claysoldiers_client";

    private CsmConstants() { }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }
}
