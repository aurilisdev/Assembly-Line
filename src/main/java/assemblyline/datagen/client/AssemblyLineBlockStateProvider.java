package assemblyline.datagen.client;

import assemblyline.AssemblyLine;
import assemblyline.common.block.subtype.SubtypeAssemblyMachine;
import assemblyline.registers.AssemblyLineBlocks;
import net.minecraft.data.PackOutput;
import voltaic.datagen.utils.client.BaseBlockstateProvider;

public class AssemblyLineBlockStateProvider extends BaseBlockstateProvider {

    // 1.21.4: the ExistingFileHelper constructor parameter is gone along with the
    // helper, BaseModelProvider declares getName() abstract, and the registration
    // hook was renamed from registerStatesAndModels() to registerModels().
    public AssemblyLineBlockStateProvider(PackOutput output) {
	super(output, AssemblyLine.ID);
    }

    @Override
    public String getName() {
	return "Block States: " + modID;
    }

    @Override
    protected void registerModels() {

	simpleColumnBlock(AssemblyLineBlocks.BLOCKS_ASSEMBLYMACHINES.getValue(SubtypeAssemblyMachine.crate),
		blockLoc("crate"), blockLoc("cratetop"), true);
	simpleColumnBlock(AssemblyLineBlocks.BLOCKS_ASSEMBLYMACHINES.getValue(SubtypeAssemblyMachine.cratemedium),
		blockLoc("cratemedium"), blockLoc("cratetop"), true);
	simpleColumnBlock(AssemblyLineBlocks.BLOCKS_ASSEMBLYMACHINES.getValue(SubtypeAssemblyMachine.cratelarge),
		blockLoc("cratelarge"), blockLoc("cratetop"), true);

	horrRotatedBlock(AssemblyLineBlocks.BLOCKS_ASSEMBLYMACHINES.getValue(SubtypeAssemblyMachine.autocrafter),
		existingBlock(AssemblyLineBlocks.BLOCKS_ASSEMBLYMACHINES.getValue(SubtypeAssemblyMachine.autocrafter)),
		true);
	horrRotatedBlock(AssemblyLineBlocks.BLOCKS_ASSEMBLYMACHINES.getValue(SubtypeAssemblyMachine.blockbreaker),
		existingBlock(blockLoc("blockbreakerbase")), 270, 90, false);
	horrRotatedBlock(AssemblyLineBlocks.BLOCKS_ASSEMBLYMACHINES.getValue(SubtypeAssemblyMachine.blockplacer),
		existingBlock(AssemblyLineBlocks.BLOCKS_ASSEMBLYMACHINES.getValue(SubtypeAssemblyMachine.blockplacer)),
		true);
	horrRotatedBlock(AssemblyLineBlocks.BLOCK_CONVEYORBELT, existingBlock(blockLoc("conveyorbelt")), true);
	horrRotatedBlock(AssemblyLineBlocks.BLOCK_DETECTOR, existingBlock(AssemblyLineBlocks.BLOCK_DETECTOR), true);
	horrRotatedBlock(AssemblyLineBlocks.BLOCKS_ASSEMBLYMACHINES.getValue(SubtypeAssemblyMachine.farmer),
		existingBlock(AssemblyLineBlocks.BLOCKS_ASSEMBLYMACHINES.getValue(SubtypeAssemblyMachine.farmer)),
		true);
	horrRotatedBlock(AssemblyLineBlocks.BLOCKS_ASSEMBLYMACHINES.getValue(SubtypeAssemblyMachine.mobgrinder),
		existingBlock(blockLoc("mobgrinderbase")), 270, 90, false);
	horrRotatedBlock(AssemblyLineBlocks.BLOCKS_ASSEMBLYMACHINES.getValue(SubtypeAssemblyMachine.rancher),
		existingBlock(AssemblyLineBlocks.BLOCKS_ASSEMBLYMACHINES.getValue(SubtypeAssemblyMachine.rancher)), 270,
		90, true);
	horrRotatedBlock(AssemblyLineBlocks.BLOCK_SORTERBELT, existingBlock(AssemblyLineBlocks.BLOCK_SORTERBELT), true);

    }

}
