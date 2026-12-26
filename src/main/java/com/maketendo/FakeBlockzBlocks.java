package com.maketendo;

import com.maketendo.blockentities.FakeBlockEntity;
import com.maketendo.blocks.FakeBlock;
import com.maketendo.items.FakeBlockItem;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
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
    public static final DataComponentType<Identifier> MIMICKED_BLOCK = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, FakeBlockzMod.id("block"),
            DataComponentType.<Identifier>builder().persistent(Identifier.CODEC).networkSynchronized(Identifier.STREAM_CODEC).build());

    public static Block FAKE_BLOCK;
    public static Item FAKE_BLOCK_ITEM;
    public static BlockEntityType<FakeBlockEntity> BLOCK_ENTITY;

    public static void init() {
        Identifier id = FakeBlockzMod.id("fake_block");
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);

        FAKE_BLOCK = Registry.register(BuiltInRegistries.BLOCK, blockKey,
                new FakeBlock(BlockBehaviour.Properties.of().setId(blockKey).noOcclusion().noCollision().noLootTable()));

        FAKE_BLOCK_ITEM = Registry.register(BuiltInRegistries.ITEM, itemKey,
                new FakeBlockItem(FAKE_BLOCK, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));

        BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id,
                FabricBlockEntityTypeBuilder.<FakeBlockEntity>create(FakeBlockEntity::new, FAKE_BLOCK).build());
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