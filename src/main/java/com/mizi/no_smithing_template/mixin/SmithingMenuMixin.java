package com.mizi.no_smithing_template.mixin;

import com.mizi.no_smithing_template.Config;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = SmithingMenu.class, priority = 1000)
public abstract class SmithingMenuMixin extends ItemCombinerMenu {

    @Shadow @Final private Level level;
    @Shadow @Final private List<RecipeHolder<SmithingRecipe>> recipes;
    @Shadow @Nullable private RecipeHolder<SmithingRecipe> selectedRecipe;

    @SuppressWarnings("ConstantConditions")
    public SmithingMenuMixin() {
        super(null, 0, null, ContainerLevelAccess.NULL);
    }

    @Inject(method = "createInputSlotDefinitions", at = @At("HEAD"), cancellable = true)
    protected void onCreateInputSlotDefinitions(CallbackInfoReturnable<ItemCombinerMenuSlotDefinition> cir) {
        cir.setReturnValue(ItemCombinerMenuSlotDefinition.create()
                .withSlot(0, 8, 48, (stack) -> true)
                .withSlot(1, 26, 48, (stack) -> this.recipes.stream().anyMatch((recipe) -> recipe.value().isBaseIngredient(stack)))
                .withSlot(2, 44, 48, (stack) -> this.recipes.stream().anyMatch((recipe) -> recipe.value().isAdditionIngredient(stack)))
                .withResultSlot(3, 98, 48)
                .build());
    }

    @Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
    protected void onMayPickup(Player pPlayer, boolean pHasStack, CallbackInfoReturnable<Boolean> cir) {
        if (this.selectedRecipe != null) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
    private void onCreateResult(CallbackInfo ci) {
        ItemStack template = this.inputSlots.getItem(0);
        ItemStack base = this.inputSlots.getItem(1);
        ItemStack addition = this.inputSlots.getItem(2);

        if (template.isEmpty() && !base.isEmpty() && !addition.isEmpty()) {

            if (Config.isTemplateRequired(base)) {
                return;
            }

            SmithingRecipeInput input = new SmithingRecipeInput(template, base, addition);
            HolderLookup.Provider registries = this.level.registryAccess();

            for (RecipeHolder<SmithingRecipe> recipeHolder : this.recipes) {
                SmithingRecipe recipe = recipeHolder.value();
                if (recipe.isBaseIngredient(base) && recipe.isAdditionIngredient(addition)) {
                    try {
                        ItemStack resultStack = recipe.assemble(input, registries);

                        if (!resultStack.isEmpty() && resultStack.isItemEnabled(this.level.enabledFeatures())) {

                            if (Config.isTemplateRequired(resultStack)) {
                                return;
                            }

                            this.selectedRecipe = recipeHolder;
                            this.resultSlots.setRecipeUsed(recipeHolder);
                            this.resultSlots.setItem(0, resultStack);
                            ci.cancel();
                            return;
                        }
                    } catch (Exception ignored) {
                    }
                }
            }
        }
    }
}