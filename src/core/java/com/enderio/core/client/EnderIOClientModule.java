package com.enderio.core.client;

/**
 * Client half of {@link com.enderio.core.common.EnderIOModule}, listed under {@code enderio:module_client}.
 */
public interface EnderIOClientModule {
    String ENTRYPOINT = "enderio:module_client";

    void onInitializeClient();
}
