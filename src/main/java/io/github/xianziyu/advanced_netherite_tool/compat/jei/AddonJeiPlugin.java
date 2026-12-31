package io.github.xianziyu.advanced_netherite_tool.compat.jei;

import io.github.xianziyu.advanced_netherite_tool.Advanced_netherite_tool;
import io.github.xianziyu.advanced_netherite_tool.common.item.AddonWolfArmorItem;
import io.github.xianziyu.advanced_netherite_tool.core.registry.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.vanilla.IJeiAnvilRecipe;
import mezz.jei.api.recipe.vanilla.IVanillaRecipeFactory;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Optional JEI integration (JEI is compileOnly, not a runtime dependency).
 * The anvil full-repair of wolf armor is handled by AnvilUpdateEvent, which JEI's built-in
 * material repair preview ignores (it always shows the vanilla 25% repair). This plugin hides
 * that preview for our wolf armors and shows a full-repair anvil recipe instead.
 */
@JeiPlugin
public class AddonJeiPlugin implements IModPlugin {
    private static final Identifier UID = Identifier.fromNamespaceAndPath(Advanced_netherite_tool.MODID, "jei_plugin");

    @Override
    public Identifier getPluginUid() {
        return UID;
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        IVanillaRecipeFactory factory = registration.getVanillaRecipeFactory();
        Collection<ItemStack> allStacks = registration.getIngredientManager().getAllItemStacks();
        List<Item> armors = ModItems.allWolfArmors().stream().<Item>map(DeferredItem::get).toList();
        List<IJeiAnvilRecipe> recipes = new ArrayList<>();
        for (Item item : armors) {
            if (!(item instanceof AddonWolfArmorItem armor)) {
                continue;
            }
            List<ItemStack> materials = allStacks.stream()
                    .filter(stack -> !stack.isEmpty() && armor.canRepairWith(stack))
                    .map(stack -> stack.copyWithCount(1))
                    .toList();
            if (materials.isEmpty()) {
                continue;
            }
            ItemStack damaged = new ItemStack(item);
            damaged.setDamageValue(damaged.getMaxDamage());
            ItemStack output = new ItemStack(item);
            Identifier itemId = BuiltInRegistries.ITEM.getKey(item);
            recipes.add(factory.createAnvilRecipe(
                    List.of(damaged),
                    materials,
                    List.of(output),
                    Identifier.fromNamespaceAndPath(Advanced_netherite_tool.MODID, "anvil/full_repair/" + itemId.getPath())
            ));
        }
        if (!recipes.isEmpty()) {
            registration.addRecipes(RecipeTypes.ANVIL, recipes);
        }
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        IRecipeManager recipeManager = jeiRuntime.getRecipeManager();
        List<IJeiAnvilRecipe> partialRepairs = recipeManager.createRecipeLookup(RecipeTypes.ANVIL).get()
                .filter(AddonJeiPlugin::isVanillaPartialMaterialRepair)
                .toList();
        if (!partialRepairs.isEmpty()) {
            recipeManager.hideRecipes(RecipeTypes.ANVIL, partialRepairs);
        }
    }

    private static boolean isVanillaPartialMaterialRepair(IJeiAnvilRecipe recipe) {
        if (recipe.getLeftInputs().size() != 1 || recipe.getOutputs().size() != 1) {
            return false;
        }
        ItemStack left = recipe.getLeftInputs().getFirst();
        if (!(left.getItem() instanceof AddonWolfArmorItem)) {
            return false;
        }
        ItemStack output = recipe.getOutputs().getFirst();
        if (!output.is(left.getItem()) || !output.isDamaged()) {
            return false;
        }
        // Self-repair (armor + armor) keeps the vanilla preview; only the material repair is full-repair for us.
        return recipe.getRightInputs().stream().noneMatch(stack -> stack.getItem() instanceof AddonWolfArmorItem);
    }
}