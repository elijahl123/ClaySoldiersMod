/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.api.client;

/**
 * Registry for soldier render hooks.
 */
public interface IRenderHookRegistry
{
    boolean registerSoldierHook(ISoldierRenderHook renderer);
}
