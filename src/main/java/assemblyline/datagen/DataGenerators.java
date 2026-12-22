package assemblyline.datagen;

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
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import voltaic.datagen.utils.client.BaseLangKeyProvider;

/**
 * MC 26.3 port.
 *
 * Recipe and loot providers are no longer DataProviders: the datapack registry gatherer
 * builds them from GatherDataRegistryEntriesEvent with bootstrap contexts, so they moved
 * out of the addProvider wiring (see voltaic.datagen.DataGenerators and the Ballistix /
 * Modular Forcefields ports). Assembly Line has no worldgen or damage-type registries of
 * its own, so there is no .add(...) here. The tag provider, advancement provider and the
 * client assets still run from GatherDataEvent.Client in one clientData run;
 * getLookupProvider() is gone and the reloadable lookup chain covers them (the gatherer
 * pipeline binds item defaults itself, so the explicit DataGenComponents wrap is no
 * longer needed).
 */
@EventBusSubscriber(modid = AssemblyLine.ID, value = Dist.CLIENT)
public class DataGenerators {

	@SubscribeEvent
	public static void gatherDataRegistryEntries(GatherDataRegistryEntriesEvent event) {
		event
			.lootTable(new LootTableProvider.SubProviderEntry(AssemblyLineLootTablesProvider::new,
				LootContextParamSets.BLOCK))
			//
			.recipe(AssemblyLineRecipeProvider::new);
	}

	@SubscribeEvent
	public static void gatherData(GatherDataEvent.Client event) {

		DataGenerator generator = event.getGenerator();

		PackOutput output = generator.getPackOutput();

		CompletableFuture<HolderLookup.Provider> lookupProvider = event.getReloadableLookupProvider();

		event.addProvider(new AssemblyLineAdvancementProvider(output, lookupProvider));

		event.addProvider(new AssemblyLineBlockTagsProvider(output, lookupProvider));

		event.addProvider(new AssemblyLineBlockStateProvider(output));
		event.addProvider(new AssemblyLineItemModelsProvider(output));
		event.addProvider(new AssemblyLineLangKeyProvider(output, BaseLangKeyProvider.Locale.EN_US));
		event.addProvider(new AssemblyLineSoundProvider(output));

	}

}
