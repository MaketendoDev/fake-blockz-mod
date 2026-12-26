package com.maketendo.fabric;

import com.maketendo.FakeBlockzBlocks;
import com.maketendo.renderers.FakeBlockEntityRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.WritableRegistry;

public class FakeBlockzFabricClient implements ClientModInitializer {
    @Override
    @SuppressWarnings("unchecked")
    public void onInitializeClient() {
        BlockEntityRenderers.register((WritableRegistry<BlockEntityRendererProvider<?, ?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, FakeBlockzBlocks.BLOCK_ENTITY, FakeBlockEntityRenderer::new);
    }
}