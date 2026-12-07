package assemblyline.common.tile;

import javax.annotation.Nullable;

import assemblyline.common.block.subtype.SubtypeAssemblyMachine;
import assemblyline.registers.AssemblyLineBlocks;
import assemblyline.registers.AssemblyLineTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import voltaic.prefab.properties.PropertyManager;
import voltaic.prefab.tile.GenericTile;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentInventory;
import voltaic.prefab.tile.components.type.ComponentPacketHandler;
import voltaic.prefab.tile.components.type.ComponentTickable;

public class TileCrate extends GenericTile {

    public final int size;
    @Nullable
    private Item currentItemType;

    public TileCrate(BlockPos worldPosition, BlockState blockState) {
	super(AssemblyLineTiles.TILE_CRATE.get(), worldPosition, blockState);

	int size = 64;

	if (blockState.is(AssemblyLineBlocks.BLOCKS_ASSEMBLYMACHINES.getValue(SubtypeAssemblyMachine.crate))) {
	    size = 64;
	} else if (blockState
		.is(AssemblyLineBlocks.BLOCKS_ASSEMBLYMACHINES.getValue(SubtypeAssemblyMachine.cratemedium))) {
	    size = 128;
	} else if (blockState
		.is(AssemblyLineBlocks.BLOCKS_ASSEMBLYMACHINES.getValue(SubtypeAssemblyMachine.cratelarge))) {
	    size = 256;
	}

	this.size = size;

	Integer[] allSlots = new Integer[size];
	for (int i = 0; i < size; i++) {
	    allSlots[i] = i;
	}

	addComponent(new ComponentPacketHandler(this));
	addComponent(new ComponentInventory(this, ComponentInventory.InventoryBuilder.newInv().forceSize(this.size))
		.valid(this::isItemValidForSlot).setSlotsForAllDirections(allSlots));
	addComponent(new ComponentTickable(this));
    }

    @Override
    public void load(CompoundTag tag) {
	// Voltaic restores the backing list directly, without an inventory-change callback.
	boolean loadsInventory = tag.getCompound(PropertyManager.NBT_KEY).contains("machineinventory");
	super.load(tag);
	if (loadsInventory) {
	    updateCurrentItemType(getComponent(IComponentType.Inventory));
	}
    }

    @Override
    public void onInventoryChange(ComponentInventory inv, int slot) {
	super.onInventoryChange(inv, slot);
	updateCurrentItemType(inv);
    }

    private void updateCurrentItemType(ComponentInventory inv) {
	currentItemType = null;
	for (int i = 0; i < inv.getContainerSize(); i++) {
	    ItemStack s = inv.getItem(i);
	    if (!s.isEmpty()) {
		currentItemType = s.getItem();
		break;
	    }
	}
    }

    public boolean isItemValidForSlot(int index, ItemStack stack, ComponentInventory inv) {
	return stack.isEmpty() || currentItemType == null || stack.getItem() == currentItemType;
    }

    public int getCount() {
	int count = 0;
	ComponentInventory inv = getComponent(IComponentType.Inventory);
	count = 0;
	for (int i = 0; i < inv.getContainerSize(); i++) {
	    ItemStack stack = inv.getItem(i);
	    if (!stack.isEmpty()) {
		count += stack.getCount();
	    }
	}

	return count;
    }

    @Override
    public int getComparatorSignal() {
	ComponentInventory inv = getComponent(IComponentType.Inventory);
	return (int) ((double) getCount() / (double) Math.max(1, inv.getContainerSize()) * 15.0);
    }

    @Override
    public InteractionResult use(Player player, InteractionHand hand, BlockHitResult result) {
	if (!player.isShiftKeyDown()) {
	    player.setItemInHand(hand, HopperBlockEntity.addItem(player.getInventory(),
		    getComponent(IComponentType.Inventory), player.getItemInHand(hand), Direction.EAST));
	    return InteractionResult.CONSUME;
	}
	ComponentInventory inv = getComponent(IComponentType.Inventory);
	for (int i = 0; i < inv.getContainerSize(); i++) {
	    ItemStack stack = inv.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.UP, null).resolve().get()
		    .extractItem(i, inv.getMaxStackSize(), level.isClientSide());
	    if (!stack.isEmpty()) {
		if (!level.isClientSide()) {
		    ItemEntity item = new ItemEntity(level, player.getX() + 0.5, player.getY() + 0.5,
			    player.getZ() + 0.5, stack);
		    level.addFreshEntity(item);
		}
		return InteractionResult.CONSUME;
	    }
	}
	return InteractionResult.FAIL;
    }
}
