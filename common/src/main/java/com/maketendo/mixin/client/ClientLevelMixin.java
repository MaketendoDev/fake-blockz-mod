package com.maketendo.mixin.client;

import com.maketendo.blockentities.FakeBlockEntity;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
    @ModifyVariable(method = "addDestroyBlockEffect", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private BlockState fakeblockz$changeParticleState(BlockState original, BlockPos pos) {
        ClientLevel level = (ClientLevel) (Object) this;
        if (level.getBlockEntity(pos) instanceof FakeBlockEntity entity) {
            BlockState mimicked = entity.getMimickedState();
            if (mimicked != null) return mimicked;
        }
        return original;
    }
}