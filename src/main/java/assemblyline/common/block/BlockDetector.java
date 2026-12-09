package assemblyline.common.block;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import assemblyline.common.tile.belt.TileDetector;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import voltaic.common.block.states.VoltaicBlockStates;
import voltaic.prefab.block.GenericEntityBlockWaterloggable;

public class BlockDetector extends GenericEntityBlockWaterloggable {

    public BlockDetector(ResourceLocation id) {
	super(Properties.ofFullCopy(Blocks.IRON_BLOCK).setId(ResourceKey.create(Registries.BLOCK, id)).strength(3.5F)
		.sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion());
	registerDefaultState(stateDefinition.any().setValue(VoltaicBlockStates.FACING, Direction.NORTH));
    }

    @Override
    public boolean isSignalSource(BlockState state) {
	return true;
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
	BlockState stateForPlacement = super.getStateForPlacement(context);
	if (stateForPlacement == null)
	    return null;

	return stateForPlacement.setValue(VoltaicBlockStates.FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
	super.createBlockStateDefinition(builder);
	builder.add(VoltaicBlockStates.FACING);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
	return new TileDetector(pos, state);
    }

    @SuppressWarnings("null")
    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
	return null;
    }
}
