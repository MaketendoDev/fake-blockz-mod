package com.maketendo.items;

import com.maketendo.FakeBlockzBlocks;
import com.maketendo.blockentities.FakeBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class FakeBlockItem extends BlockItem {
    public FakeBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult place(BlockPlaceContext context) {
        Identifier id = context.getItemInHand().get(FakeBlockzBlocks.MIMICKED_BLOCK);
        BlockState mimicked = id == null ? null : BuiltInRegistries.BLOCK.getValue(id).getStateForPlacement(context);

        InteractionResult result = super.place(context);

        if (result.consumesAction() && mimicked != null && !context.getLevel().isClientSide()
                && context.getLevel().getBlockEntity(context.getClickedPos()) instanceof FakeBlockEntity entity) {
            entity.setMimickedState(mimicked);
        }
        return result;
    }

    @Override
    public Component getName(ItemStack stack) {
        Identifier id = stack.get(FakeBlockzBlocks.MIMICKED_BLOCK);
        if (id == null) return super.getName(stack);

        return BuiltInRegistries.BLOCK.getValue(id).getName().append(" (Fake)");
    }
}