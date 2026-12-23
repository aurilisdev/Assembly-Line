package assemblyline.client.render.tile;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;

import assemblyline.client.AssemblyLineClientRegister;
import assemblyline.common.settings.AssemblyLineConfig;
import assemblyline.common.tile.TileMobGrinder;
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

public class RenderMobGrinder extends AbstractTileRenderer<TileMobGrinder> {
    public RenderMobGrinder(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileMobGrinder grinder, float partialTicks, PoseStack matrixStackIn,
	    GeometryBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn, Vec3 cameraPos) {
	double progress = 0;
	if (grinder.<ComponentElectrodynamic>requireComponent(IComponentType.Electrodynamic)
		.getJoulesStored() >= AssemblyLineConfig.getInstance().MOBGRINDER_USAGE.getAsDouble()
			* grinder.powerUsageMultiplier.getValue()) {
	    progress = System.currentTimeMillis() % 150 / 150.0 * 360.0;
	}

	BlockStateModelPart ibakedmodel = AssemblyLineClientRegister
		.standaloneModel(AssemblyLineClientRegister.MODEL_MOBGRINDERSIDEWHEEL);
	matrixStackIn.pushPose();
	RenderingUtils.prepareRotationalTileModel(grinder, matrixStackIn);
	matrixStackIn.mulPose(new Matrix4f().set(MathUtils.rotQuaternionDeg(0, 0, 90)));
	// matrixStackIn.mulPose(new Quaternion(0, 0, 90, true));
	matrixStackIn.translate(1.0 / 16.0, 6.0 / 16.0, 2.5 / 16.0);
	matrixStackIn.mulPose(new Matrix4f().set(MathUtils.rotQuaternionDeg((float) -progress, 0, 0)));
	// matrixStackIn.mulPose(new Quaternion((float) -progress, 0, 0, true));
	RenderingUtils.renderModel(ibakedmodel, ChunkSectionLayer.SOLID, matrixStackIn, bufferIn, combinedLightIn,
		combinedOverlayIn);
	matrixStackIn.popPose();

	matrixStackIn.pushPose();
	RenderingUtils.prepareRotationalTileModel(grinder, matrixStackIn);
	matrixStackIn.mulPose(new Matrix4f().set(MathUtils.rotQuaternionDeg(0, 0, 90)));
	// matrixStackIn.mulPose(new Quaternion(0, 0, 90, true));
	matrixStackIn.translate(1.0 / 16.0, 6.0 / 16.0, -2.5 / 16.0);
	matrixStackIn.mulPose(new Matrix4f().set(MathUtils.rotQuaternionDeg((float) progress, 0, 0)));
	// matrixStackIn.mulPose(new Quaternion((float) progress, 0, 0, true));
	RenderingUtils.renderModel(ibakedmodel, ChunkSectionLayer.SOLID, matrixStackIn, bufferIn, combinedLightIn,
		combinedOverlayIn);
	matrixStackIn.popPose();

	ibakedmodel = AssemblyLineClientRegister
		.standaloneModel(AssemblyLineClientRegister.MODEL_MOBGRINDERCENTERWHEEL);
	matrixStackIn.pushPose();
	RenderingUtils.prepareRotationalTileModel(grinder, matrixStackIn);
	matrixStackIn.mulPose(new Matrix4f().set(MathUtils.rotQuaternionDeg(0, 0, 90)));
	// matrixStackIn.mulPose(new Quaternion(0, 0, 90, true));
	matrixStackIn.translate(1.0 / 16.0, 6.0 / 16.0, 0);
	matrixStackIn.mulPose(new Matrix4f().set(MathUtils.rotQuaternionDeg((float) progress, 0, 0)));
	// matrixStackIn.mulPose(new Quaternion((float) progress, 0, 0, true));
	RenderingUtils.renderModel(ibakedmodel, ChunkSectionLayer.SOLID, matrixStackIn, bufferIn, combinedLightIn,
		combinedOverlayIn);
	matrixStackIn.popPose();
    }
}
