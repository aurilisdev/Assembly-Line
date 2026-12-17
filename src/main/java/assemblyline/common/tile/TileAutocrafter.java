package assemblyline.common.tile;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import assemblyline.common.inventory.container.ContainerAutocrafter;
import assemblyline.common.settings.AssemblyLineConfig;
import assemblyline.registers.AssemblyLineTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import voltaic.prefab.tile.GenericTile;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentContainerProvider;
import voltaic.prefab.tile.components.type.ComponentElectrodynamic;
import voltaic.prefab.tile.components.type.ComponentForgeEnergy;
import voltaic.prefab.tile.components.type.ComponentInventory;
import voltaic.prefab.tile.components.type.ComponentTickable;
import voltaic.prefab.utilities.BlockEntityUtils;

public class TileAutocrafter extends GenericTile {

    // public boolean isPowered = false;

    public TileAutocrafter(BlockPos worldPosition, BlockState blockState) {
	super(AssemblyLineTiles.TILE_AUTOCRAFTER.get(), worldPosition, blockState);
	addComponent(new ComponentTickable(this).tickServer(this::tickServer));
	addComponent(new ComponentElectrodynamic(this, false, true)
		.maxJoules(AssemblyLineConfig.getInstance().AUTOCRAFTER_USAGE.getAsDouble() * 20)
		.setInputDirections(BlockEntityUtils.MachineDirection.values()));
	addComponent(new ComponentInventory(this, ComponentInventory.InventoryBuilder.newInv().inputs(9).outputs(1))
		//
		.setSlotsByDirection(BlockEntityUtils.MachineDirection.BOTTOM, 9)
		//
		.setSlotsByDirection(BlockEntityUtils.MachineDirection.TOP, 1, 3, 4, 5, 7)
		//
		.setSlotsByDirection(BlockEntityUtils.MachineDirection.BACK, 6, 7, 8)
		//
		.setSlotsByDirection(BlockEntityUtils.MachineDirection.FRONT, 0, 1, 2)
		//
		.setSlotsByDirection(BlockEntityUtils.MachineDirection.LEFT, 2, 5, 8)
		//
		.setSlotsByDirection(BlockEntityUtils.MachineDirection.RIGHT, 0, 3, 6));
	addComponent(new ComponentContainerProvider("autocrafter", this)
		.createMenu((id, player) -> new ContainerAutocrafter(id, player,
			requireComponent(IComponentType.Inventory), getCoordsArray())));
	addComponent(new ComponentForgeEnergy(this));
    }

    // MC 1.21.4 port: the hand-rolled shaped/shapeless matchers were removed.
    // ShapedRecipe.getIngredients() now returns List<Optional<Ingredient>> and
    // ShapelessRecipe no longer exposes its ingredients at all, while
    // RecipeManager.getAllRecipesFor was dropped outright. The vanilla matcher —
    // RecipeManager.getRecipeFor(type, CraftingInput, level) — is the exact same
    // machinery the crafting table uses (including mirrored shaped patterns), so
    // feeding it the 3x3 input grid preserves the autocrafter's behaviour with a
    // fraction of the code.

    /** Builds the 3x3 CraftingInput from inventory slots 0-8 (the craft inputs). */
    private static CraftingInput craftInput(ComponentInventory inventory) {
	List<ItemStack> grid = new ArrayList<>(9);
	for (int i = 0; i < 9; i++) {
	    grid.add(inventory.getItem(i));
	}
	return CraftingInput.of(3, 3, grid);
    }

    public void tickServer(Level level, ComponentTickable tick) {
	ComponentElectrodynamic electro = requireComponent(IComponentType.Electrodynamic);
	boolean canContinue = electro.getJoulesStored() >= AssemblyLineConfig.getInstance().AUTOCRAFTER_USAGE
		.getAsDouble();
	if (tick.getTicks() % 20 == 0) {
	    if (canContinue) {
		ComponentInventory inventory = requireComponent(IComponentType.Inventory);
		for (int i = 0; i < 9; i++) {
		    if (inventory.getItem(i).getCount() == 1) {
			canContinue = false;
		    }
		}
		if (canContinue) {
		    MinecraftServer server = level.getServer();
		    if (server == null) {
			return;
		    }
		    CraftingInput input = craftInput(inventory);
		    ItemStack result = ItemStack.EMPTY;
		    canContinue = false;
		    Optional<RecipeHolder<CraftingRecipe>> match = server.getRecipeManager()
			    .getRecipeFor(RecipeType.CRAFTING, input, level);
		    if (match.isPresent()) {
			// getResultItem was removed in 1.21.4; assemble against the actual grid.
			// MC 26.1: the registryAccess parameter was dropped from Recipe#assemble.
			result = match.get().value().assemble(input);
			canContinue = true;
		    }
		    if (canContinue) {
			ItemStack currentItemStack = inventory.getItem(9);
			if (currentItemStack.isEmpty() || ItemStack.isSameItem(result, currentItemStack)
				&& currentItemStack.getCount() + result.getCount() <= result.getMaxStackSize()) {
			    for (int i = 0; i < 9; i++) {
				inventory.getItem(i).shrink(1);
			    }
			    if (currentItemStack.isEmpty()) {
				inventory.setItem(9, result.copy());
			    } else {
				currentItemStack.grow(result.getCount());
			    }
			    electro.joules(electro.getJoulesStored()
				    - AssemblyLineConfig.getInstance().AUTOCRAFTER_USAGE.getAsDouble());
			}
		    }
		}
	    }
	}
    }
}
