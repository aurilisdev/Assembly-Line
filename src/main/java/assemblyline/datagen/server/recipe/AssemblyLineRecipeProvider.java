package assemblyline.datagen.server.recipe;

import assemblyline.datagen.server.recipe.vanilla.AssemblyLineCraftingTableRecipes;
import net.minecraft.advancements.Advancement;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.crafting.Recipe;
import voltaic.datagen.utils.server.recipe.BaseRecipeProvider;

/**
 * MC 26.3 port (mirrors BallistixRecipeProvider).
 *
 * RecipeProvider.Runner is gone and providers are no longer DataProviders - the
 * datapack registry gatherer builds this one via .recipe(...) with the recipe
 * and advancement bootstrap contexts, wired in
 * assemblyline.datagen.DataGenerators. The generator list lives directly in
 * addRecipes(), exactly like the Voltaic / Electrodynamics / Nuclear Science /
 * Modular Forcefields / Ballistix ports.
 */
public class AssemblyLineRecipeProvider extends BaseRecipeProvider {

    public AssemblyLineRecipeProvider(BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
	super(recipes, advancements);
    }

    @Override
    public void addRecipes() {
	generators.add(new AssemblyLineCraftingTableRecipes());
    }

}
