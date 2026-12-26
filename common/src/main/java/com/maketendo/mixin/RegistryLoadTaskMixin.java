package com.maketendo.mixin;

import com.maketendo.FakeBlockzRecipes;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryLoadTask;
import net.minecraft.world.item.crafting.Recipe;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RegistryLoadTask.class)
public abstract class RegistryLoadTaskMixin<T> {
    @Shadow @Final WritableRegistry<T> registry;

    @Inject(method = "freezeRegistry", at = @At("HEAD"))
    @SuppressWarnings("unchecked")
    private void fakeblocks$addRecipes(CallbackInfoReturnable<Boolean> cir) {
        if (registry.key().identifier().equals(Registries.RECIPE.identifier())) {
            FakeBlockzRecipes.addRecipes((WritableRegistry<Recipe<?>>) (Object) registry);
        }
    }
}