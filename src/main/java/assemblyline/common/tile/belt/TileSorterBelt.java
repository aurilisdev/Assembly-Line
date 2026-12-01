package assemblyline.common.tile.belt;

import assemblyline.common.inventory.container.ContainerSorterBelt;
import assemblyline.common.tile.belt.utils.ConveyorBeltProperties;
import assemblyline.common.tile.belt.utils.ConveyorClass;
import assemblyline.common.tile.belt.utils.ConveyorType;
import assemblyline.common.tile.belt.utils.GenericTileConveyorBelt;
import assemblyline.registers.AssemblyLineTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentContainerProvider;
import voltaic.prefab.tile.components.type.ComponentInventory;

public class TileSorterBelt extends GenericTileConveyorBelt {

    public static final int FILTERS_PER_SIDE = 9;
    public static final int FILTER_COUNT = 2 * FILTERS_PER_SIDE;

    public TileSorterBelt(BlockPos worldPosition, BlockState blockState) {
	super(AssemblyLineTiles.TILE_SORTERBELT.get(), worldPosition, blockState,
		ConveyorBeltProperties.builder(ConveyorClass.REGULAR).setNoPuller().setInvSize(1 + FILTER_COUNT));
	addComponent(new ComponentContainerProvider("sorterbelt", this)
		.createMenu((id, player) -> new ContainerSorterBelt(id, player,
			requireComponent(IComponentType.Inventory), getCoordsArray())));
    }

    /**
     * Cargo travels straight until it passes the middle of the sorter, then leaves
     * through the side of the first filter that matches it (the left pane is
     * checked first, so it wins for duplicate filters), or straight on if none
     * match.
     */
    @Override
    public Direction getDirectionForNext(int cargo) {
	Direction forward = getDirectionForNext();
	ItemStack onBelt = getItemOnBelt(cargo);
	if (onBelt.isEmpty() || progressAlong(cargo, forward) < 0)
	    return forward;

	ComponentInventory inv = requireComponent(IComponentType.Inventory);
	for (int i = 1; i <= FILTER_COUNT; i++) {
	    if (ItemStack.isSameItemSameComponents(inv.getItem(i), onBelt))
		return i <= FILTERS_PER_SIDE ? forward.getCounterClockWise() : forward.getClockWise();
	}
	return forward;
    }

    /** Sorters centre cargo on the belt: the sorting opening is narrow. */
    @Override
    protected double maxLaneOffset() {
	return 0;
    }

    @Override
    public ConveyorType getConveyorType() {
	return ConveyorType.HORIZONTAL;
    }

    /** Sorters are always flat. */
    @Override
    public void cycleConveyorType() {
    }

}
