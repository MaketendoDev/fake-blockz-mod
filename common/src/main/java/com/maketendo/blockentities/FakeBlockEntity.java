package com.maketendo.blockentities;

import com.maketendo.FakeBlockzBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class FakeBlockEntity extends BlockEntity {

    private Identifier mimickedBlockId;
    private BlockState mimickedState;

    public BlockEntity displayEntity;

    public FakeBlockEntity(BlockPos pos, BlockState state) {
        super(FakeBlockzBlocks.BLOCK_ENTITY, pos, state);
    }

    public Identifier getMimickedBlockId() {
        return mimickedBlockId;
    }

    public BlockState getMimickedState() {
        if (mimickedBlockId == null) return null;
        if (mimickedState != null
                && BuiltInRegistries.BLOCK.getKey(mimickedState.getBlock()).equals(mimickedBlockId)) {
            return mimickedState;
        }
        return BuiltInRegistries.BLOCK.getValue(mimickedBlockId).defaultBlockState();
    }

    public void setMimickedState(BlockState state) {
        mimickedState = state;
        displayEntity = null;
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        mimickedBlockId = components.get(FakeBlockzBlocks.MIMICKED_BLOCK);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(FakeBlockzBlocks.MIMICKED_BLOCK, mimickedBlockId);
    }

    @Override
    public void removeComponentsFromTag(ValueOutput output) {
        output.discard("Block");
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.storeNullable("Block", Identifier.CODEC, mimickedBlockId);
        output.storeNullable("State", BlockState.CODEC, mimickedState);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        mimickedBlockId = input.read("Block", Identifier.CODEC).orElse(null);
        mimickedState = input.read("State", BlockState.CODEC).orElse(null);
        displayEntity = null;
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}