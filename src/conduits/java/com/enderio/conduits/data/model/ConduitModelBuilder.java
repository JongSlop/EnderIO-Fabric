package com.enderio.conduits.data.model;

import com.enderio.EnderIO;
import io.github.fabricators_of_create.porting_lib.models.generators.CustomLoaderBuilder;
import io.github.fabricators_of_create.porting_lib.models.generators.ModelBuilder;
import io.github.fabricators_of_create.porting_lib.data.ExistingFileHelper;

public class ConduitModelBuilder<T extends ModelBuilder<T>> extends CustomLoaderBuilder<T> {

    public static <T extends ModelBuilder<T>> ConduitModelBuilder<T> begin(T parent, ExistingFileHelper existingFileHelper) {
        return new ConduitModelBuilder<>(parent, existingFileHelper);
    }

    protected ConduitModelBuilder(T parent, ExistingFileHelper existingFileHelper) {
        super(EnderIO.loc("conduit"), parent, existingFileHelper);
    }
}
