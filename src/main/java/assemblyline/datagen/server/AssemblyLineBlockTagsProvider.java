package assemblyline.datagen.server;

import java.util.concurrent.CompletableFuture;

import assemblyline.registers.AssemblyLineBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import voltaic.common.block.BlockMachine;

public class AssemblyLineBlockTagsProvider extends BlockTagsProvider {

    // MC 26.4: BlockTagsProvider's trailing namespace argument is gone; only
    // (PackOutput, CompletableFuture<HolderLookup.Provider>) remains (see
    // NS/Ballistix precedent).
    public AssemblyLineBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
	super(output, lookupProvider);
    }

    // MC 26.2: tag datagen adds ResourceKeys, not runtime values. The covariant
    // appender keeps the
    // value-based add(...) call sites below unchanged (same pattern as the other
    // campaign mods).
    @Override
    protected ValueTagAppender<Block> tag(TagKey<Block> tag) {
	return new ValueTagAppender<>(super.tag(tag),
		value -> ResourceKey.create(Registries.BLOCK, BuiltInRegistries.BLOCK.getKey(value)));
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
