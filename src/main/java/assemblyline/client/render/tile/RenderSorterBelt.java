package assemblyline.client.render.tile;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;

import assemblyline.client.AssemblyLineClientRegister;
import assemblyline.common.tile.belt.TileSorterBelt;
import assemblyline.common.tile.belt.utils.ConveyorType;
import assemblyline.common.tile.belt.utils.GenericTileConveyorBelt;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.client.render.GeometryBufferSource;
import voltaic.prefab.utilities.RenderingUtils;
import voltaic.prefab.utilities.math.MathUtils;

public class RenderSorterBelt extends AbstractTileRenderer<TileSorterBelt> {

    public RenderSorterBelt(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileSorterBelt tile, float partialTicks, PoseStack matrixStackIn, GeometryBufferSource bufferIn,
	    int combinedLightIn, int combinedOverlayIn, Vec3 cameraPos) {
	renderCargo(tile, partialTicks, matrixStackIn, bufferIn, combinedLightIn, combinedOverlayIn);
	renderTread(tile, matrixStackIn, bufferIn, combinedLightIn, combinedOverlayIn);
    }

    private void renderCargo(TileSorterBelt tile, float partialTicks, PoseStack pose, GeometryBufferSource buffer,
	    int light, int overlay) {
	for (int cargo = 0; cargo < GenericTileConveyorBelt.CARGO_CAPACITY; cargo++) {
	    ItemStack stack = tile.getItemOnBelt(cargo);
	    if (stack.isEmpty())
		continue;
	    boolean blockItem = stack.getItem() instanceof BlockItem;
	    Direction travel = tile.getRenderItemDirection(cargo);

	    pose.pushPose();
	    RenderConveyorBelt.poseBeltItem(pose, tile.getRenderItemLocation(cargo, partialTicks), blockItem,
		    ConveyorType.HORIZONTAL, travel);
	    // A laid-flat sprite's local Z, not its Y, points up from the belt.
	    if (travel.getAxis() == Direction.Axis.X)
		pose.mulPose(new Matrix4f()
			.set(MathUtils.rotVectorQuaternionDeg(90, blockItem ? MathUtils.YN : MathUtils.ZN)));
	    renderItem(stack, ItemDisplayContext.NONE, light, overlay, pose, buffer, tile.getLevel(), 0);
	    pose.popPose();
	}
    }

    private static void renderTread(TileSorterBelt tile, PoseStack pose, GeometryBufferSource buffer, int light,
	    int overlay) {
	pose.pushPose();
	pose.translate(0, 1 / 16.0, 0);
	RenderingUtils.prepareRotationalTileModel(tile, pose);
	RenderingUtils.renderModel(
		AssemblyLineClientRegister
			.standaloneModel(tile.isTreadMoving() ? AssemblyLineClientRegister.MODEL_SORTERBELT_RUNNING
				: AssemblyLineClientRegister.MODEL_SORTERBELT),
		ChunkSectionLayer.SOLID, pose, buffer, light, overlay);
	pose.popPose();
    }

}
