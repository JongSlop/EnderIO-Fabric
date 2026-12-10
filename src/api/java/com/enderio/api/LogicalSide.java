package com.enderio.api;

/**
 * The logical side code runs on. Replaces Forge's LogicalSide; only used for {@link UseOnly} documentation.
 */
public enum LogicalSide {
    CLIENT,
    SERVER;

    public boolean isClient() {
        return this == CLIENT;
    }

    public boolean isServer() {
        return this == SERVER;
    }
}
