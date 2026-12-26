package com.maketendo;

import com.maketendo.blockentities.FakeBlockEntity;
import com.maketendo.blocks.FakeBlock;
import com.maketendo.items.FakeBlockItem;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class FakeBlockzBlocks {
    public static DataComponentType<Identifier> MIMICKED_BLOCK;
    public static Block FAKE_BLOCK;
    public static Item FAKE_BLOCK_ITEM;
    public static BlockEntityType<FakeBlockEntity> BLOCK_ENTITY;

    public static void registerComponents() {
        MIMICKED_BLOCK = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, FakeBlockz.id("block"),
                DataComponentType.<Identifier>builder().persistent(Identifier.CODEC).networkSynchronized(Identifier.STREAM_CODEC).build());
    }

    public static void registerBlocks() {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, FakeBlockz.id("fake_block"));
        FAKE_BLOCK = Registry.register(BuiltInRegistries.BLOCK, key,
                new FakeBlock(BlockBehaviour.Properties.of().setId(key).noOcclusion().noCollision().noLootTable()));
    }

    public static void registerItems() {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, FakeBlockz.id("fake_block"));
        FAKE_BLOCK_ITEM = Registry.register(BuiltInRegistries.ITEM, key,
                new FakeBlockItem(FAKE_BLOCK, new Item.Properties().setId(key).useBlockDescriptionPrefix()));
    }

    public static void registerBlockEntity(BlockEntityType<FakeBlockEntity> type) {
        BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, FakeBlockz.id("fake_block"), type);
    }

    public static ItemStack createStackFor(Identifier blockId) {
        ItemStack stack = new ItemStack(FAKE_BLOCK_ITEM);
        stack.set(MIMICKED_BLOCK, blockId);

        Item mimicked = BuiltInRegistries.BLOCK.getValue(blockId).asItem();
        Block block = BuiltInRegistries.BLOCK.getValue(blockId);
        if (block == Blocks.WATER) mimicked = Items.WATER_BUCKET;
        if (block == Blocks.LAVA) mimicked = Items.LAVA_BUCKET;

        if (mimicked != Items.AIR) {
            stack.set(DataComponents.ITEM_MODEL, BuiltInRegistries.ITEM.getKey(mimicked));
        }
        return stack;
    }
}