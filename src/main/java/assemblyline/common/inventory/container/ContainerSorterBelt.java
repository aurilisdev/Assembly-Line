package assemblyline.common.inventory.container;

import assemblyline.common.tile.belt.TileSorterBelt;
import assemblyline.registers.AssemblyLineMenuTypes;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import voltaic.prefab.inventory.container.slot.item.SlotGeneric;
import voltaic.prefab.inventory.container.types.GenericContainerBlockEntity;

public class ContainerSorterBelt extends GenericContainerBlockEntity<TileSorterBelt> {

    public ContainerSorterBelt(int id, Inventory playerinv) {
	this(id, playerinv, new SimpleContainer(TileSorterBelt.FILTER_COUNT + TileSorterBelt.CARGO_CAPACITY),
		new SimpleContainerData(3));
    }

    public ContainerSorterBelt(int id, Inventory playerinv, Container inventory, ContainerData inventorydata) {
	super(AssemblyLineMenuTypes.CONTAINER_SORTERBELT.get(), id, playerinv, inventory, inventorydata);
    }

    /**
     * Two 3x3 filter panes. They sit at inventory indices 1..18 (slot 0 is cargo),
     * which keeps old saves valid.
     */
    @Override
    public void addInventorySlots(Container inv, Inventory playerinv) {
	addFilterPane(inv, 8);
	addFilterPane(inv, 18 * 3 + 62);
    }

    private void addFilterPane(Container inv, int x) {
	for (int row = 0; row < 3; ++row) {
	    for (int column = 0; column < 3; ++column) {
		addSlot(new SlotGeneric(inv, nextIndex() + 1, x + column * 18, 17 + row * 18));
	    }
	}
    }
}
