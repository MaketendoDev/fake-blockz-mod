package com.maketendo.fabric;

import com.maketendo.FakeBlockz;
import com.maketendo.FakeBlockzBlocks;
import com.maketendo.blockentities.FakeBlockEntity;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class FakeBlockzFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        FakeBlockzBlocks.registerComponents();
        FakeBlockzBlocks.registerBlocks();
        FakeBlockzBlocks.registerItems();
        FakeBlockzBlocks.registerBlockEntity(FabricBlockEntityTypeBuilder
                .<FakeBlockEntity>create(FakeBlockEntity::new, FakeBlockzBlocks.FAKE_BLOCK).build());
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, FakeBlockz.id("fake_blocks"),
                FakeBlockz.configureTab(FabricCreativeModeTab.builder()).displayItems((params, output) -> FakeBlockz.addTabItems(output::accept)).build());
    }
}