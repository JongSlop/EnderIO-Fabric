package com.enderio.base.common.init;

import com.enderio.api.capability.ICoordinateSelectionHolder;
import com.enderio.api.capability.IDarkSteelUpgradable;
import com.enderio.api.capability.IEntityStorage;
import com.enderio.api.capability.IOwner;
import com.enderio.api.capability.ISideConfig;
import com.enderio.api.capability.IToggled;
import com.enderio.api.capacitor.ICapacitorData;
import com.enderio.api.filter.FluidStackFilter;
import com.enderio.api.filter.ItemStackFilter;
import com.enderio.api.filter.ResourceFilter;
import com.enderio.api.capability.Capability;

public class EIOCapabilities {
    public static final Capability<IEntityStorage> ENTITY_STORAGE = Capability.create("enderio:entity_storage");

    public static final Capability<IToggled> TOGGLED = Capability.create("enderio:toggled");

    public static final Capability<IOwner> OWNER = Capability.create("enderio:owner");

    public static final Capability<ICapacitorData> CAPACITOR = Capability.create("enderio:capacitor");

    public static final Capability<ICoordinateSelectionHolder> COORDINATE_SELECTION_HOLDER = Capability.create("enderio:coordinate_selection_holder");

    public static final Capability<IDarkSteelUpgradable> DARK_STEEL_UPGRADABLE = Capability.create("enderio:dark_steel_upgradable");

    public static final Capability<ISideConfig> SIDE_CONFIG = Capability.create("enderio:side_config");

    public static final Capability<ResourceFilter> FILTER = Capability.create("enderio:filter");
}
