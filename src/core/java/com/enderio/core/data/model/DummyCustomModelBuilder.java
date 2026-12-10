package com.enderio.core.data.model;

import com.enderio.core.EnderCore;
import io.github.fabricators_of_create.porting_lib.models.generators.CustomLoaderBuilder;
import io.github.fabricators_of_create.porting_lib.models.generators.ModelBuilder;
import io.github.fabricators_of_create.porting_lib.data.ExistingFileHelper;

public class DummyCustomModelBuilder<T extends ModelBuilder<T>> extends CustomLoaderBuilder<T> {

    public static <T extends ModelBuilder<T>> DummyCustomModelBuilder<T> begin(T parent, ExistingFileHelper existingFileHelper) {
        return new DummyCustomModelBuilder<>(parent, existingFileHelper);
    }

    protected DummyCustomModelBuilder(T parent, ExistingFileHelper existingFileHelper) {
        super(EnderCore.loc("dummy"), parent, existingFileHelper);
    }
}
