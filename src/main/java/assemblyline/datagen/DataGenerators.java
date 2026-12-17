package assemblyline.datagen;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import assemblyline.AssemblyLine;
import assemblyline.datagen.client.AssemblyLineBlockStateProvider;
import assemblyline.datagen.client.AssemblyLineItemModelsProvider;
import assemblyline.datagen.client.AssemblyLineLangKeyProvider;
import assemblyline.datagen.client.AssemblyLineSoundProvider;
import assemblyline.datagen.server.AssemblyLineAdvancementProvider;
import assemblyline.datagen.server.AssemblyLineBlockTagsProvider;
import assemblyline.datagen.server.AssemblyLineLootTablesProvider;
import assemblyline.datagen.server.recipe.AssemblyLineRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import voltaic.datagen.utils.client.BaseLangKeyProvider;
import voltaic.datagen.utils.server.DataGenComponents;

/**
 * MC 1.21.4 split datagen into GatherDataEvent.Client / GatherDataEvent.Server
 * and replaced the Gradle "data" run with clientData / serverData. Split
 * generation is supported but discouraged (two runs, two output folders), so
 * Assembly Line - like Voltaic, Electrodynamics, Nuclear Science, Modular
 * Forcefields and Ballistix - generates BOTH client assets and server data from
 * one clientData run via GatherDataEvent.Client.
 *
 * Consequences of the split applied here: - event.includeClient() /
 * event.includeServer() were removed; the run type alone decides what runs, so
 * the two if-blocks collapsed into one. - event.getExistingFileHelper() was
 * removed together with net.neoforged.neoforge.common.data.ExistingFileHelper;
 * no helper is threaded in. - addProvider no longer takes a leading boolean
 * "enabled" flag, and it hangs off the event rather than the DataGenerator. -
 * the listener is registered on the client dist only, since it hangs off
 * GatherDataEvent.Client.
 */
@EventBusSubscriber(modid = AssemblyLine.ID, value = Dist.CLIENT)
public class DataGenerators {

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {

	PackOutput output = event.getGenerator().getPackOutput();

	// MC 26.1: Holder.Reference#components() is null until the default components are
	// bound, which crashes datagen providers that build ItemStacks ("Components not
	// bound yet"). Same wrap as Electrodynamics, Nuclear Science and Ballistix.
	CompletableFuture<HolderLookup.Provider> lookupProvider = DataGenComponents.bindDefaultComponents(
		event.getLookupProvider());

	event.addProvider(new LootTableProvider(output, Collections.emptySet(),
		List.of(new LootTableProvider.SubProviderEntry(AssemblyLineLootTablesProvider::new,
			LootContextParamSets.BLOCK)),
		lookupProvider));
	event.addProvider(new AssemblyLineRecipeProvider(output, lookupProvider));
	event.addProvider(new AssemblyLineAdvancementProvider(output, lookupProvider));

	event.addProvider(new AssemblyLineBlockTagsProvider(output, lookupProvider));

	event.addProvider(new AssemblyLineBlockStateProvider(output));
	event.addProvider(new AssemblyLineItemModelsProvider(output));
	event.addProvider(new AssemblyLineLangKeyProvider(output, BaseLangKeyProvider.Locale.EN_US));
	event.addProvider(new AssemblyLineSoundProvider(output));

    }

}