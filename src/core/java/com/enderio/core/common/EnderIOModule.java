package com.enderio.core.common;

/**
 * A part of EnderIO (machines, conduits, armory) that the main initializer runs. Listed under the
 * {@code enderio:module} entrypoint in fabric.mod.json.
 */
public interface EnderIOModule {
    String ENTRYPOINT = "enderio:module";

    /**
     * Create registry entries and register event callbacks. Registrate entries are registered after every module ran.
     */
    void onInitialize();

    /**
     * Called once every registry entry exists.
     */
    default void afterRegistration() {
    }
}
