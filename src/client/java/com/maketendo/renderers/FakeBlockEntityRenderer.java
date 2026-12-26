package com.maketendo.renderers;

import com.maketendo.blockentities.FakeBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class FakeBlockEntityRenderer implements BlockEntityRenderer<FakeBlockEntity, FakeBlockEntityRenderState> {
    private final BlockEntityRenderDispatcher dispatcher;

    public FakeBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        dispatcher = context.blockEntityRenderDispatcher();
    }

    @Override
    public FakeBlockEntityRenderState createRenderState() {
        return new FakeBlockEntityRenderState();
    }

    @Override
    public void extractRenderState(FakeBlockEntity entity, FakeBlockEntityRenderState state, float tickProgress, Vec3 cameraPos, @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderer.super.extractRenderState(entity, state, tickProgress, cameraPos, crumblingOverlay);
        state.mimicked = null;
        state.extraRenderer = null;
        state.fluidSprite = null;

        BlockState blockState = entity.getMimickedState();
        if (blockState == null || !(entity.getLevel() instanceof ClientLevel level)) return;

        if (blockState.getBlock() instanceof LiquidBlock) {
            FluidModel fluid = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(blockState.getFluidState());
            state.fluidSprite = fluid.stillMaterial().sprite();
            state.fluidColor = fluid.tintSource() == null ? -1 : 0xFF000000 | fluid.tintSource().colorInWorld(blockState, level, entity.getBlockPos());
            state.fluidLight = blockState.getLightEmission() > 0 ? 0xF000F0 : state.lightCoords;
            return;
        }

        extractBlockEntity(entity, level, blockState, state, tickProgress, cameraPos, crumblingOverlay);
        if (blockState.getRenderShape() != RenderShape.MODEL) return;

        MovingBlockRenderState mimicked = new MovingBlockRenderState();
        mimicked.blockState = blockState;
        mimicked.blockPos = entity.getBlockPos();
        mimicked.randomSeedPos = entity.getBlockPos();
        mimicked.biome = level.getBiome(entity.getBlockPos());
        mimicked.cardinalLighting = level.cardinalLighting();
        mimicked.lightEngine = level.getLightEngine();
        state.mimicked = mimicked;
    }
    private void extractBlockEntity(FakeBlockEntity entity, ClientLevel level, BlockState blockState, FakeBlockEntityRenderState state, float tickProgress, Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        if (!(blockState.getBlock() instanceof EntityBlock entityBlock)) return;

        if (entity.displayEntity == null) {
            entity.displayEntity = entityBlock.newBlockEntity(entity.getBlockPos(), blockState);
            if (entity.displayEntity == null) return;
            entity.displayEntity.setLevel(level);
        }

        BlockEntityRenderer<BlockEntity, BlockEntityRenderState> renderer = dispatcher.getRenderer(entity.displayEntity);
        if (renderer == null) return;

        state.extraRenderer = renderer;
        state.extraState = renderer.createRenderState();
        renderer.extractRenderState(entity.displayEntity, state.extraState, tickProgress, cameraPos, crumblingOverlay);
    }

    @Override
    public void submit(FakeBlockEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.mimicked != null) collector.submitMovingBlock(poseStack, state.mimicked, 0);
        if (state.fluidSprite != null) {
            TextureAtlasSprite sprite = state.fluidSprite;
            int color = state.fluidColor;
            int light = state.fluidLight;
            collector.submitCustomGeometry(poseStack, Sheets.translucentBlockItemSheet(),
                    (pose, buffer) -> drawFluid(pose, buffer, sprite, color, light));
        }
        if (state.extraRenderer != null) {
            state.extraRenderer.submit(state.extraState, poseStack, collector, camera);
        }
    }

    private static void drawFluid(PoseStack.Pose pose, VertexConsumer buffer, TextureAtlasSprite sprite, int color, int light) {
        float h = 8f / 9f;
        float[][][] faces = {
                {{0, 0, 0}, {1, 0, 0}, {1, 0, 1}, {0, 0, 1}, {0, -1, 0}},
                {{0, h, 0}, {0, h, 1}, {1, h, 1}, {1, h, 0}, {0, 1, 0}},
                {{1, 0, 0}, {0, 0, 0}, {0, h, 0}, {1, h, 0}, {0, 0, -1}},
                {{0, 0, 1}, {1, 0, 1}, {1, h, 1}, {0, h, 1}, {0, 0, 1}},
                {{0, 0, 0}, {0, 0, 1}, {0, h, 1}, {0, h, 0}, {-1, 0, 0}},
                {{1, 0, 1}, {1, 0, 0}, {1, h, 0}, {1, h, 1}, {1, 0, 0}}
        }; // kill me
        float[] u = {sprite.getU0(), sprite.getU1(), sprite.getU1(), sprite.getU0()};
        float[] v = {sprite.getV1(), sprite.getV1(), sprite.getV0(), sprite.getV0()};

        for (float[][] face : faces) {
            float[] normal = face[4];
            for (int i = 0; i < 4; i++) {
                buffer.addVertex(pose, face[i][0], face[i][1], face[i][2]).setColor(color).setUv(u[i], v[i]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, normal[0], normal[1], normal[2]);
            }
        }
    }
}