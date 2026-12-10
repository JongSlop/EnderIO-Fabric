package com.enderio.base.mixin;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SimpleCookingSerializer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Lets smelting/blasting recipes give more than one item, written as {@code "result": {"item": ..., "count": n}} like
 * on Forge. A plain string result is untouched, so vanilla and other mods' recipes parse exactly as before.
 */
@Mixin(SimpleCookingSerializer.class)
public class SimpleCookingSerializerMixin {
    private static final String FROM_JSON = "fromJson(Lnet/minecraft/resources/ResourceLocation;Lcom/google/gson/JsonObject;)Lnet/minecraft/world/item/crafting/AbstractCookingRecipe;";

    @WrapOperation(method = FROM_JSON, at = @At(value = "INVOKE", target = "Lnet/minecraft/util/GsonHelper;getAsString(Lcom/google/gson/JsonObject;Ljava/lang/String;)Ljava/lang/String;"))
    private String enderio$readObjectResult(JsonObject json, String key, Operation<String> original) {
        JsonElement result = json.get(key);
        if ("result".equals(key) && result != null && result.isJsonObject()) {
            return GsonHelper.getAsString(result.getAsJsonObject(), "item");
        }
        return original.call(json, key);
    }

    @ModifyExpressionValue(method = FROM_JSON, at = @At(value = "NEW", target = "(Lnet/minecraft/world/level/ItemLike;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack enderio$applyResultCount(ItemStack stack, ResourceLocation id, JsonObject json) {
        JsonElement result = json.get("result");
        if (result != null && result.isJsonObject()) {
            stack.setCount(GsonHelper.getAsInt(result.getAsJsonObject(), "count", 1));
        }
        return stack;
    }
}
