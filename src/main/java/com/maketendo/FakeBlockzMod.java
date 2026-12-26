package com.maketendo;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.event.registry.DynamicRegistrySetupCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.Blocks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FakeBlockzMod implements ModInitializer {
	public static final String MOD_ID = "fakeblocks";
	public static final Logger LOGGER = LoggerFactory.getLogger(FakeBlockzMod.MOD_ID);

	@Override
	public void onInitialize() {
		FakeBlockzBlocks.init();

		CreativeModeTab tab = FabricCreativeModeTab.builder()
				.icon(() -> FakeBlockzBlocks.createStackFor(BuiltInRegistries.BLOCK.getKey(Blocks.GRASS_BLOCK)))
				.title(Component.literal("Fake Blockz"))
				.displayItems((params, output) -> BuiltInRegistries.BLOCK.forEach(block -> {
					Identifier blockId = BuiltInRegistries.BLOCK.getKey(block);
					if (block != Blocks.AIR && !blockId.getNamespace().equals(MOD_ID)) {
						output.accept(FakeBlockzBlocks.createStackFor(blockId));
					}
				}))
				.build();

		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("fake_blocks"), tab);

		DynamicRegistrySetupCallback.EVENT.register(view -> view.getOptional(Registries.RECIPE).ifPresent(FakeBlockzRecipes::addRecipes));
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}