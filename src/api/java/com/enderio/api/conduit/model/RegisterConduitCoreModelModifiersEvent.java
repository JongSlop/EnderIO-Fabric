package com.enderio.api.conduit.model;

import com.enderio.api.conduit.ConduitData;
import com.enderio.api.conduit.ConduitType;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RegisterConduitCoreModelModifiersEvent {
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
        void register(RegisterConduitCoreModelModifiersEvent event);
    }

    public interface ConduitCoreModelModifierFactory<T extends ConduitData<T>> {
        ConduitCoreModelModifier<T> createModifier();
    }

    private final Map<ConduitType<?>, ConduitCoreModelModifierFactory<?>> modifiers = new ConcurrentHashMap<>();

    public <T extends ConduitData<T>> void register(ConduitType<T> type, ConduitCoreModelModifierFactory<T> modifierFactory) {
        modifiers.put(type, modifierFactory);
    }

    public Map<ConduitType<?>, ConduitCoreModelModifierFactory<?>> getModifiers() {
        return Map.copyOf(modifiers);
    }
}
