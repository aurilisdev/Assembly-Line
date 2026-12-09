package assemblyline.datagen.server.recipe;

import java.util.concurrent.CompletableFuture;

import assemblyline.datagen.server.recipe.vanilla.AssemblyLineCraftingTableRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import voltaic.datagen.utils.server.recipe.BaseRecipeProvider;

/**
 * MC 1.21.4 port.
 *
 * RecipeProvider is no longer a DataProvider, so DataGenerators can no longer
 * hand it to addProvider directly. RecipeProvider.Runner is the DataProvider
 * now: it owns the PackOutput and creates the real provider once the registry
 * lookup future completes. This mirrors NeoForge's own
 * NeoForgeRecipeProvider.Runner and the Voltaic / Electrodynamics / Nuclear
 * Science / Modular Forcefields / Ballistix ports.
 *
 * The generator list moved into the inner provider, because BaseRecipeProvider
 * already owns generators plus the registries/output those
 * AbstractRecipeGenerator instances need.
 */
public class AssemblyLineRecipeProvider extends RecipeProvider.Runner {

    public AssemblyLineRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
	super(output, lookupProvider);
    }

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
	return new AssemblyLineRecipes(registries, output);
    }

    @Override
    public String getName() {
	return "Assembly Line Recipes";
    }

    private static class AssemblyLineRecipes extends BaseRecipeProvider {

	protected AssemblyLineRecipes(HolderLookup.Provider registries, RecipeOutput output) {
	    super(registries, output);
	}

	@Override
	public void addRecipes() {
	    generators.add(new AssemblyLineCraftingTableRecipes());
	}

    }

}