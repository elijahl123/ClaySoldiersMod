/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.api.client;

import de.sanandrew.mods.claysoldiers.api.client.lexicon.ILexiconRegistry;
import de.sanandrew.mods.claysoldiers.api.client.soldier.ISoldierRender;

/**
 * The client side part of a Clay Soldiers plugin. Register implementations with the entrypoint {@code claysoldiers_client} in the <tt>fabric.mod.json</tt> of a mod.
 */
public interface ICsmClientPlugin
{
    /** The name of the entrypoint which client plugins are loaded from. */
    String ENTRYPOINT = "claysoldiers_client";

    /**
     * Called once on startup. Use it to register listeners for client events, like {@link ClayModelRotationEvent}.
     */
    default void registerCsmClientEvents() { }

    /**
     * Called each time the soldier renderer is created, which happens on startup and when resource packs are reloaded.
     * Use it to register additional render layers.
     *
     * @param renderer the soldier renderer
     */
    default void registerSoldierRenderLayer(ISoldierRender renderer) { }

    /**
     * Called each time the soldier renderer is created, which happens on startup and when resource packs are reloaded.
     * Use it to register render hooks.
     *
     * @param registry the registry for render hooks
     */
    default void registerSoldierRenderHook(IRenderHookRegistry registry) { }

    /**
     * Called once on startup. Use it to register additional groups and entries to the lexicon.
     *
     * @param registry the lexicon
     */
    default void registerLexicon(ILexiconRegistry registry) { }
}
