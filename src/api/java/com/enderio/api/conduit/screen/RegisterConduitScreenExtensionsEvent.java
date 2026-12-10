package com.enderio.api.conduit.screen;

import com.enderio.api.conduit.ConduitData;
import com.enderio.api.conduit.ConduitType;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RegisterConduitScreenExtensionsEvent {
    /**
     * Fired once on the client while models/screens are being set up. Register through {@code EVENT.register(...)}.
     */
    public static final Event<Listener> EVENT = EventFactory.createArrayBacked(Listener.class, listeners -> event -> {
        for (Listener listener : listeners) {
            listener.register(event);
        }
    });

    @FunctionalInterface
    public interface Listener {
        void register(RegisterConduitScreenExtensionsEvent event);
    }

    public interface ConduitScreenExtensionFactory<T extends ConduitData<T>> {
        ConduitScreenExtension<T> createExtension();
    }

    private final Map<ConduitType<?>, ConduitScreenExtensionFactory<?>> extensions = new ConcurrentHashMap<>();

    public <T extends ConduitData<T>> void register(ConduitType<T> type, ConduitScreenExtensionFactory<T> extensionFactory) {
        extensions.put(type, extensionFactory);
    }

    public Map<ConduitType<?>, ConduitScreenExtensionFactory<?>> getExtensions() {
        return Map.copyOf(extensions);
    }
}
