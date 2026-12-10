package com.enderio.api.capability;

/**
 * A key for a kind of object a block entity, item or entity can expose (an item handler, an energy storage, ...).
 * Replaces Forge's capability keys. Keys are compared by identity, so create each one once and keep it in a constant.
 */
public final class Capability<T> {
    private final String name;

    private Capability(String name) {
        this.name = name;
    }

    public static <T> Capability<T> create(String name) {
        return new Capability<>(name);
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return "Capability[" + name + "]";
    }
}
