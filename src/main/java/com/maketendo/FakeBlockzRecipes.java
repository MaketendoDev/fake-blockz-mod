package com.maketendo;

import com.google.gson.JsonObject;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.google.gson.JsonElement;
import net.fabricmc.fabric.api.event.registry.DynamicRegistrySetupCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FakeBlockzRecipes {
    public static void addRecipes(Registry<Recipe<?>> recipes) {
        DynamicOps<JsonElement> ops = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY).createSerializationContext(JsonOps.INSTANCE);
        int count = 0;

        for (Block block : BuiltInRegistries.BLOCK) {
            Identifier blockId = BuiltInRegistries.BLOCK.getKey(block);
            if (block == Blocks.AIR || blockId.getNamespace().equals(FakeBlockzMod.MOD_ID)) continue;

            Item input = block.asItem();
            if (block == Blocks.WATER) input = Items.WATER_BUCKET;
            if (block == Blocks.LAVA) input = Items.LAVA_BUCKET;
            if (input == Items.AIR) continue;

            String inputId = BuiltInRegistries.ITEM.getKey(input).toString();

            //one of the most ugliest thing i've ever made, i swear there is a better way.
            JsonObject components = new JsonObject();
            components.addProperty("fakeblocks:block", blockId.toString());
            components.addProperty("minecraft:item_model", inputId);

            JsonObject result = new JsonObject();
            result.addProperty("id", "fakeblocks:fake_block");
            result.addProperty("count", 1);
            result.add("components", components);

            JsonObject json = new JsonObject();
            json.addProperty("type", "minecraft:stonecutting");
            json.addProperty("ingredient", inputId);
            json.add("result", result);

            Identifier recipeId = FakeBlockzMod.id(
                    "stonecutting/" + blockId.getNamespace() + "/" + blockId.getPath());
            Registry.register(recipes, ResourceKey.create(Registries.RECIPE, recipeId),
                    Recipe.DIRECT_CODEC.parse(ops, json).getOrThrow());
            count++;
        }

        FakeBlockzMod.LOGGER.info("Added {} fake block stonecutter recipes", count);
    }
}