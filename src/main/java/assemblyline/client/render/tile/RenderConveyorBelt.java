package assemblyline.client.render.tile;

import static assemblyline.common.tile.belt.utils.GenericTileConveyorBelt.CARGO_SCALE;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;

import assemblyline.client.AssemblyLineClientRegister;
import assemblyline.common.tile.belt.TileConveyorBelt;
import assemblyline.common.tile.belt.utils.ConveyorType;
import assemblyline.common.tile.belt.utils.GenericTileConveyorBelt;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.client.render.GeometryBufferSource;
import voltaic.prefab.utilities.RenderingUtils;
import voltaic.prefab.utilities.math.MathUtils;

public class RenderConveyorBelt extends AbstractTileRenderer<TileConveyorBelt> {

    /**
     * The tread of a ramp is about a model pixel higher at its low end than a flat
     * tread.
     */
    private static final float FLAT_TREAD_HEIGHT = 5.0F / 16;
    private static final float RAMP_TREAD_HEIGHT = 6.0F / 16;

    public RenderConveyorBelt(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileConveyorBelt tile, float partialTicks, PoseStack matrixStackIn,
	    GeometryBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn, Vec3 cameraPos) {
	Level level = tile.getLevel();
	if (level == null)
	    return;

	renderCargo(tile, level, partialTicks, matrixStackIn, bufferIn, combinedLightIn, combinedOverlayIn);
	renderTread(tile, level, matrixStackIn, bufferIn, combinedLightIn, combinedOverlayIn);
	if (tile.isPusher.getValue() || tile.isPuller.getValue())
	    renderManipulators(tile, level, matrixStackIn, bufferIn, combinedLightIn, combinedOverlayIn);
    }

    private void renderCargo(TileConveyorBelt tile, Level level, float partialTicks, PoseStack pose,
	    GeometryBufferSource buffer, int light, int overlay) {
	for (int cargo = 0; cargo < GenericTileConveyorBelt.CARGO_CAPACITY; cargo++) {
	    ItemStack stack = tile.getItemOnBelt(cargo);
	    if (stack.isEmpty())
		continue;
	    pose.pushPose();
	    poseBeltItem(pose, tile.getRenderItemLocation(cargo, partialTicks), stack.getItem() instanceof BlockItem,
		    tile.getConveyorType(), tile.getRenderItemDirection(cargo));
	    // MC 1.21.11 removed ItemRenderer#renderStatic; the base class records and
	    // submits an equivalent item render state.
	    renderItem(stack, ItemDisplayContext.NONE, light, overlay, pose, buffer, level, 0);
	    pose.popPose();
	}
    }

    private static void renderTread(TileConveyorBelt tile, Level level, PoseStack pose, GeometryBufferSource buffer,
	    int light, int overlay) {
	ConveyorType type = tile.getConveyorType();
	pose.pushPose();
	pose.translate(0, 1 / 16.0, 0);
	RenderingUtils.prepareRotationalTileModel(tile, pose);
	if (type == ConveyorType.SLOPED_DOWN) {
	    // The down ramp reuses the up ramp model, turned around.
	    pose.translate(0, -1, 0);
	    pose.mulPose(new Matrix4f().set(MathUtils.rotQuaternionDeg(0, 180, 0)));
	}
	RenderingUtils.renderModel(
		AssemblyLineClientRegister.standaloneModel(treadModel(tile, level, type, tile.isTreadMoving())),
		ChunkSectionLayer.SOLID, pose, buffer, light, overlay);
	pose.popPose();
    }

    private static StandaloneModelKey<BlockStateModelPart> treadModel(TileConveyorBelt tile, Level level,
	    ConveyorType type, boolean moving) {
	return switch (type) {
	case SLOPED_DOWN -> moving ? AssemblyLineClientRegister.MODEL_SLOPEDCONVEYORDOWNANIMATED
		: AssemblyLineClientRegister.MODEL_SLOPEDCONVEYORDOWN;
	case SLOPED_UP -> moving ? AssemblyLineClientRegister.MODEL_SLOPEDCONVEYORUPANIMATED
		: AssemblyLineClientRegister.MODEL_SLOPEDCONVEYORUP;
	case VERTICAL -> liftModel(tile, level, moving);
	default ->
	    moving ? AssemblyLineClientRegister.MODEL_CONVEYORANIMATED : AssemblyLineClientRegister.MODEL_CONVEYOR;
	};
    }

    /** Lift segments look different at the bottom, in the middle and at the top. */
    private static StandaloneModelKey<BlockStateModelPart> liftModel(TileConveyorBelt tile, Level level,
	    boolean moving) {
	BlockPos pos = tile.getBlockPos();
	boolean hasLiftBelow = level.getBlockEntity(pos.below()) instanceof GenericTileConveyorBelt belt
		&& belt.getConveyorType() == ConveyorType.VERTICAL;
	boolean isLast = !(level.getBlockEntity(pos.above()) instanceof GenericTileConveyorBelt);
	if (hasLiftBelow) {
	    if (isLast)
		return moving ? AssemblyLineClientRegister.MODEL_ELEVATORRUNNINGBUTLAST
			: AssemblyLineClientRegister.MODEL_ELEVATORBUTLAST;
	    return moving ? AssemblyLineClientRegister.MODEL_ELEVATORRUNNING
		    : AssemblyLineClientRegister.MODEL_ELEVATOR;
	}
	if (isLast)
	    return moving ? AssemblyLineClientRegister.MODEL_ELEVATORBOTTOMRUNNINGBUTLAST
		    : AssemblyLineClientRegister.MODEL_ELEVATORBOTTOMBUTLAST;
	return moving ? AssemblyLineClientRegister.MODEL_ELEVATORBOTTOMRUNNING
		: AssemblyLineClientRegister.MODEL_ELEVATORBOTTOM;
    }

    /**
     * The pusher sits where the belt feeds an inventory, the puller where it takes
     * from one.
     */
    private static void renderManipulators(TileConveyorBelt tile, Level level, PoseStack pose,
	    GeometryBufferSource buffer, int light, int overlay) {
	ConveyorType type = tile.getConveyorType();
	BlockStateModelPart model = AssemblyLineClientRegister
		.standaloneModel(AssemblyLineClientRegister.MODEL_MANIPULATOR);

	if (tile.isPusher.getValue()) {
	    Direction move = tile.getDirectionForNext();
	    BlockPos nextPos = tile.getNextPos(level).subtract(tile.getBlockPos());
	    pose.pushPose();
	    pose.translate(0, 1 / 16.0, 0);
	    if (type == ConveyorType.SLOPED_DOWN)
		pose.translate(0, 0.4, 0);
	    pose.translate(nextPos.getX() - move.getStepX(), nextPos.getY() - move.getStepY(),
		    nextPos.getZ() - move.getStepZ());
	    RenderingUtils.prepareRotationalTileModel(tile, pose);
	    RenderingUtils.renderModel(model, ChunkSectionLayer.SOLID, pose, buffer, light, overlay);
	    pose.popPose();
	}

	if (tile.isPuller.getValue()) {
	    pose.pushPose();
	    pose.translate(0, 1 / 16.0, 0);
	    RenderingUtils.prepareRotationalTileModel(tile, pose);
	    if (type == ConveyorType.SLOPED_UP)
		pose.translate(0, 0.4, 0);
	    pose.mulPose(new Matrix4f().set(MathUtils.rotQuaternionDeg(0, 180, 0)));
	    RenderingUtils.renderModel(model, ChunkSectionLayer.SOLID, pose, buffer, light, overlay);
	    pose.popPose();
	}
    }

    /**
     * Positions and scales an item on the tread: anchor the contact point, tilt
     * with the ramp, then lift the item along its normal. Block items stand on the
     * belt; other items lie flat.
     */
    static void poseBeltItem(PoseStack pose, Vector3f position, boolean blockItem, ConveyorType type,
	    Direction travel) {
	boolean ramp = type == ConveyorType.SLOPED_UP || type == ConveyorType.SLOPED_DOWN;
	pose.translate(position.x(), position.y() + (ramp ? RAMP_TREAD_HEIGHT : FLAT_TREAD_HEIGHT), position.z());
	if (ramp) {
	    int tilt = type == ConveyorType.SLOPED_UP ? 45 : -45;
	    if (travel.getAxis() == Direction.Axis.X)
		pose.mulPose(
			new Matrix4f().set(MathUtils.rotVectorQuaternionDeg(tilt * travel.getStepX(), MathUtils.ZP)));
	    else
		pose.mulPose(
			new Matrix4f().set(MathUtils.rotVectorQuaternionDeg(-tilt * travel.getStepZ(), MathUtils.XP)));
	}
	pose.translate(0, blockItem ? CARGO_SCALE / 2 : CARGO_SCALE / 32, 0);
	pose.scale(CARGO_SCALE, CARGO_SCALE, CARGO_SCALE);
	if (!blockItem)
	    pose.mulPose(new Matrix4f().set(MathUtils.rotVectorQuaternionDeg(90, MathUtils.XN)));
    }

    @Override
    public AABB getRenderBoundingBox(@SuppressWarnings("null")     TileConveyorBelt blockEntity) {
	return super.getRenderBoundingBox(blockEntity).inflate(3);
    }

}
