package assemblyline.client.render.tile;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;

import assemblyline.client.AssemblyLineClientRegister;
import assemblyline.common.settings.AssemblyLineConfig;
import assemblyline.common.tile.TileRancher;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.world.phys.Vec3;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.client.render.GeometryBufferSource;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentElectrodynamic;
import voltaic.prefab.utilities.RenderingUtils;
import voltaic.prefab.utilities.math.MathUtils;

public class RenderRancher extends AbstractTileRenderer<TileRancher> {
    public RenderRancher(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileRancher rancher, float partialTicks, PoseStack matrixStackIn, GeometryBufferSource bufferIn,
	    int combinedLightIn, int combinedOverlayIn, Vec3 cameraPos) {
	double progress = 0;
	if (rancher.<ComponentElectrodynamic>requireComponent(IComponentType.Electrodynamic)
		.getJoulesStored() >= AssemblyLineConfig.getInstance().RANCHER_USAGE.getAsDouble()) {
	    progress = System.currentTimeMillis() % 100 / 100.0 * 40;
	}

	// progress = Math.sin(progress ) * 50;
	BlockStateModelPart ibakedmodel = AssemblyLineClientRegister
		.standaloneModel(AssemblyLineClientRegister.MODEL_RANCHERLEFT);
	matrixStackIn.pushPose();
	RenderingUtils.prepareRotationalTileModel(rancher, matrixStackIn);
	matrixStackIn.mulPose(new Matrix4f().set(MathUtils.rotQuaternionDeg(0, 0, 90)));
	// matrixStackIn.mulPose(new Quaternion(0, 0, 90, true));
	matrixStackIn.translate(9.0 / 16.0, 3 / 16.0, 2.5 / 16.0);
	matrixStackIn.mulPose(new Matrix4f().set(MathUtils.rotQuaternionDeg((float) -progress - 50f, 0, 0)));
	// matrixStackIn.mulPose(new Quaternion((float) -progress - 50f, 0, 0, true));
	RenderingUtils.renderModel(ibakedmodel, ChunkSectionLayer.SOLID, matrixStackIn, bufferIn, combinedLightIn,
		combinedOverlayIn);
	matrixStackIn.popPose();

	ibakedmodel = AssemblyLineClientRegister.standaloneModel(AssemblyLineClientRegister.MODEL_RANCHERRIGHT);
	matrixStackIn.pushPose();
	RenderingUtils.prepareRotationalTileModel(rancher, matrixStackIn);
	matrixStackIn.mulPose(new Matrix4f().set(MathUtils.rotQuaternionDeg(0, 0, 90)));
	// matrixStackIn.mulPose(new Quaternion(0, 0, 90, true));
	matrixStackIn.translate(1.0 / 16.0, 3 / 16.0, -2.5 / 16.0);
	matrixStackIn.mulPose(new Matrix4f().set(MathUtils.rotQuaternionDeg((float) progress + 50f, 0, 0)));
	// matrixStackIn.mulPose(new Quaternion((float) progress + 50f, 0, 0, true));
	RenderingUtils.renderModel(ibakedmodel, ChunkSectionLayer.SOLID, matrixStackIn, bufferIn, combinedLightIn,
		combinedOverlayIn);
	matrixStackIn.popPose();
    }
}
