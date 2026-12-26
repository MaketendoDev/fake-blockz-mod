package com.maketendo.renderers;

import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.level.block.entity.BlockEntity;

public class FakeBlockEntityRenderState extends BlockEntityRenderState {
    public MovingBlockRenderState mimicked;
    public BlockEntityRenderer<BlockEntity, BlockEntityRenderState> extraRenderer;
    public BlockEntityRenderState extraState;
    public TextureAtlasSprite fluidSprite;
    public int fluidColor;
    public int fluidLight;
}