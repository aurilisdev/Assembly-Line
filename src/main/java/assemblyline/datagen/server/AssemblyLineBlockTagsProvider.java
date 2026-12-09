package assemblyline.datagen.server;

import java.util.concurrent.CompletableFuture;

import assemblyline.AssemblyLine;
import assemblyline.registers.AssemblyLineBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import voltaic.common.block.BlockMachine;

public class AssemblyLineBlockTagsProvider extends BlockTagsProvider {

    // 1.21.4: BlockTagsProvider's trailing ExistingFileHelper constructor argument
    // is gone along with the helper itself.
    public AssemblyLineBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
	super(output, lookupProvider, AssemblyLine.ID);
    }

    @Override
    protected void addTags(Provider provider) {

	tag(BlockTags.MINEABLE_WITH_PICKAXE).add(
		//
		AssemblyLineBlocks.BLOCK_CONVEYORBELT.get(),
		//
		AssemblyLineBlocks.BLOCK_SORTERBELT.get(),
		//
		AssemblyLineBlocks.BLOCK_DETECTOR.get()
	//
	).add(AssemblyLineBlocks.BLOCKS_ASSEMBLYMACHINES.getAllValuesArray(new BlockMachine[0]));

	tag(BlockTags.NEEDS_STONE_TOOL).add(
		//
		AssemblyLineBlocks.BLOCK_CONVEYORBELT.get(),
		//
		AssemblyLineBlocks.BLOCK_SORTERBELT.get(),
		//
		AssemblyLineBlocks.BLOCK_DETECTOR.get()
	//
	).add(AssemblyLineBlocks.BLOCKS_ASSEMBLYMACHINES.getAllValuesArray(new BlockMachine[0]));
    }

}
