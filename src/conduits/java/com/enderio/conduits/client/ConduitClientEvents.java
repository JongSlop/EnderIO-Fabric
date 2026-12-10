package com.enderio.conduits.client;

import com.enderio.conduits.client.gui.ConduitProbeOverlay;
import com.enderio.conduits.client.input.InputEventListener;

public final class ConduitClientEvents {
    private ConduitClientEvents() {
    }

    public static void register() {
        InputEventListener.register();
        ConduitHighlightEvent.register();
        ConduitProbeOverlay.register();
    }
}
