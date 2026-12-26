package com.maketendo.neoforge;

import com.maketendo.FakeBlockz;
import com.maketendo.blockentities.FakeBlockEntity;
import com.maketendo.renderers.FakeBlockEntityRenderer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

@Mod(value = FakeBlockz.MOD_ID, dist = Dist.CLIENT)
public class FakeBlockzNeoForgeClient {
    public FakeBlockzNeoForgeClient(IEventBus modBus) {
        var renderers = DependentDeferredRegister.createBlockEntityRenderers(FakeBlockz.MOD_ID);
        DeferredHolder<BlockEntityType<?>, BlockEntityType<FakeBlockEntity>> type = DeferredHolder.create(Registries.BLOCK_ENTITY_TYPE, FakeBlockz.id("fake_block"));
        renderers.registerRenderer(type, FakeBlockEntityRenderer::new);
        renderers.register(modBus);
    }
}