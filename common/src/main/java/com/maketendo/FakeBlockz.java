package com.maketendo;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.function.Consumer;

public class FakeBlockz {
    public static final String MOD_ID = "fakeblocks";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static CreativeModeTab.Builder configureTab(CreativeModeTab.Builder builder) {
        return builder.icon(() -> FakeBlockzBlocks.createStackFor(BuiltInRegistries.BLOCK.getKey(Blocks.GRASS_BLOCK))).title(Component.literal("Fake Blockz"));
    }

    public static void addTabItems(Consumer<ItemStack> output) {
        BuiltInRegistries.BLOCK.forEach(block -> {
            Identifier blockId = BuiltInRegistries.BLOCK.getKey(block);
            if (block != Blocks.AIR && !blockId.getNamespace().equals(MOD_ID)) {
                output.accept(FakeBlockzBlocks.createStackFor(blockId));
            }
        });
    }
}