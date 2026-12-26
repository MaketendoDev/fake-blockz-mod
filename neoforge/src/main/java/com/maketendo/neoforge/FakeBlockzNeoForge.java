package com.maketendo.neoforge;

import com.maketendo.FakeBlockz;
import com.maketendo.FakeBlockzBlocks;
import com.maketendo.blockentities.FakeBlockEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.RegisterEvent;
import java.util.Set;

@Mod(FakeBlockz.MOD_ID)
public class FakeBlockzNeoForge {
    public FakeBlockzNeoForge(IEventBus modBus) {
        modBus.addListener(this::register);
    }

    private void register(RegisterEvent event) {
        var key = event.getRegistryKey();

        if (key.equals(Registries.DATA_COMPONENT_TYPE)) FakeBlockzBlocks.registerComponents();
        if (key.equals(Registries.BLOCK)) FakeBlockzBlocks.registerBlocks();
        if (key.equals(Registries.ITEM)) FakeBlockzBlocks.registerItems();
        if (key.equals(Registries.BLOCK_ENTITY_TYPE)) {
            FakeBlockzBlocks.registerBlockEntity(new BlockEntityType<>(FakeBlockEntity::new, Set.of(FakeBlockzBlocks.FAKE_BLOCK)));
        }
        if (key.equals(Registries.CREATIVE_MODE_TAB)) {
            Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, FakeBlockz.id("fake_blocks"), FakeBlockz.configureTab(CreativeModeTab.builder()).displayItems((params, output) -> FakeBlockz.addTabItems(output::accept)).build());
        }
    }
}