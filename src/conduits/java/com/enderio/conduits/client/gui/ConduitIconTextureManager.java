package com.enderio.conduits.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.server.packs.resources.ResourceManager;
import java.util.concurrent.Executor;
import java.util.concurrent.CompletableFuture;
import net.minecraft.resources.ResourceLocation;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import com.enderio.EnderIO;
import com.enderio.api.conduit.ConduitType;
import com.enderio.conduits.common.init.EIOConduitTypes;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.TextureAtlasHolder;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public class ConduitIconTextureManager extends TextureAtlasHolder {

    @Nullable
    public static ConduitIconTextureManager INSTANCE;

    public ConduitIconTextureManager(TextureManager pTextureManager) {
        super(pTextureManager, EnderIO.loc("textures/atlas/conduit_icons.png"), EnderIO.loc("conduit_icons"));
        INSTANCE = this;
    }

    /**
     * Creates the atlas on the first resource reload, once the texture manager exists.
     */
    public static class ReloadListener implements IdentifiableResourceReloadListener {
        @Override
        public ResourceLocation getFabricId() {
            return EnderIO.loc("conduit_icons");
        }

        @Override
        public CompletableFuture<Void> reload(PreparationBarrier barrier, ResourceManager resourceManager, ProfilerFiller preparationsProfiler,
            ProfilerFiller reloadProfiler, Executor backgroundExecutor, Executor gameExecutor) {
            if (INSTANCE == null) {
                new ConduitIconTextureManager(Minecraft.getInstance().getTextureManager());
            }
            return INSTANCE.reload(barrier, resourceManager, preparationsProfiler, reloadProfiler, backgroundExecutor, gameExecutor);
        }
    }

    public TextureAtlasSprite get(ConduitType<?> conduitType) {
        return this.getSprite(Objects.requireNonNull(EIOConduitTypes.REGISTRY.get().getKey(conduitType)));
    }
}
