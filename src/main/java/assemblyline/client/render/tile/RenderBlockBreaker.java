package assemblyline.client.render.tile;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexConsumer;

import assemblyline.client.AssemblyLineClientRegister;
import assemblyline.common.tile.TileBlockBreaker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.client.render.GeometryBufferSource;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentTickable;
import voltaic.prefab.utilities.RenderingUtils;
import voltaic.prefab.utilities.math.MathUtils;

public class RenderBlockBreaker extends AbstractTileRenderer<TileBlockBreaker> {
    // MC 26.1: per-instance mutable state for the breaking overlay, mirroring
    // vanilla's
    // BlockFeatureRenderer fields.
    private final QuadInstance breakQuadInstance = new QuadInstance();
    private final RandomSource breakRandom = RandomSource.createThreadLocalInstance(0L);
    private final List<BlockStateModelPart> breakParts = new ArrayList<>();

    public RenderBlockBreaker(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileBlockBreaker breaker, float partialTicks, PoseStack matrixStackIn,
	    GeometryBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn, Vec3 cameraPos) {
	Level level = breaker.getLevel();
	if (level == null)
	    return;

	double progress = 0;
	if ((double) breaker.ticksSinceCheck.getValue() / (double) breaker.currentWaitTime.getValue() > 0) {
	    progress = (breaker.<ComponentTickable>requireComponent(IComponentType.Tickable).getTicks()
		    + (breaker.works.getValue() ? partialTicks : 0)) * 20;
	}

	BlockStateModelPart ibakedmodel = AssemblyLineClientRegister
		.standaloneModel(AssemblyLineClientRegister.MODEL_BLOCKBREAKERWHEEL);
	matrixStackIn.pushPose();
	RenderingUtils.prepareRotationalTileModel(breaker, matrixStackIn);
	matrixStackIn.mulPose(new Matrix4f().set(MathUtils.rotQuaternionDeg(0, 0, 90)));
	// matrixStackIn.mulPose(new Quaternion(0, 0, 90, true));
	matrixStackIn.translate(1.0 / 16.0, 6.0 / 16.0, 2.5 / 16.0);
	matrixStackIn.mulPose(new Matrix4f().set(MathUtils.rotQuaternionDeg((float) -progress, 0, 0)));
	// matrixStackIn.mulPose(new Quaternion((float) -progress, 0, 0, true));
	RenderingUtils.renderModel(ibakedmodel, ChunkSectionLayer.SOLID, matrixStackIn, bufferIn, combinedLightIn,
		combinedOverlayIn);
	matrixStackIn.popPose();

	matrixStackIn.pushPose();
	RenderingUtils.prepareRotationalTileModel(breaker, matrixStackIn);
	matrixStackIn.mulPose(new Matrix4f().set(MathUtils.rotQuaternionDeg(0, 0, 90)));
	// matrixStackIn.mulPose(new Quaternion(0, 0, 90, true));
	matrixStackIn.translate(1.0 / 16.0, 6.0 / 16.0, -2.5 / 16.0);
	matrixStackIn.mulPose(new Matrix4f().set(MathUtils.rotQuaternionDeg((float) progress, 0, 0)));
	// matrixStackIn.mulPose(new Quaternion((float) progress, 0, 0, true));
	RenderingUtils.renderModel(ibakedmodel, ChunkSectionLayer.SOLID, matrixStackIn, bufferIn, combinedLightIn,
		combinedOverlayIn);
	matrixStackIn.popPose();

	if ((double) breaker.ticksSinceCheck.getValue() / (double) breaker.currentWaitTime.getValue() <= 0)
	    return;

	matrixStackIn.pushPose();
	Direction breaking = breaker.getFacing().getOpposite();
	BlockPos offset = breaker.getBlockPos().relative(breaking);
	BlockState state = level.getBlockState(offset);
	PoseStack.Pose pose = matrixStackIn.last();
	// MC 26.2: renderBuffers().crumblingBufferSource() is gone, but
	// ModelBakery.DESTROY_TYPES
	// survived as plain RenderTypes and the recording GeometryBufferSource accepts
	// any render
	// type - replaying routes the decal quads through the same
	// submit-custom-geometry path.
	VertexConsumer vertexconsumer1 = new SheetedDecalTextureGenerator(
		bufferIn.getBuffer(ModelBakery.DESTROY_TYPES.get((int) (Math.min(breaker.progress.getValue(), 1) * 9))),
		pose, 1.0F);

	matrixStackIn.translate(breaking.getStepX(), 0, breaking.getStepZ());
	// MC 26.1: BlockRenderDispatcher#getBlockRenderer()/renderBreakingTexture are
	// gone.
	// Vanilla draws the destroy stages state-driven in
	// BlockFeatureRenderer#renderBreakingBlockModelSubmits: collect the block
	// state's
	// model parts and put their quads into the crumbling decal generator with fixed
	// full-bright light coords, no overlay and no tint, seeded from the block
	// state.
	// Mirrored here (pose is aliased to the tile transform above, exactly as the
	// old
	// five-argument call relied on) so the wheel keeps rendering the same crumbling
	// overlay at the relative position.
	BlockStateModel breakModel = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state);
	breakQuadInstance.setLightCoords(15728880);
	breakQuadInstance.setOverlayCoords(OverlayTexture.NO_OVERLAY);
	breakRandom.setSeed(state.getSeed(offset));
	try {
	    breakParts.clear();
	    breakModel.collectParts(BlockAndTintGetter.EMPTY, BlockPos.ZERO, Blocks.AIR.defaultBlockState(),
		    breakRandom, breakParts);
	    for (BlockStateModelPart part : breakParts) {
		for (Direction direction : Direction.values()) {
		    for (BakedQuad quad : part.getQuads(direction)) {
			breakQuadInstance.setColor(-1);
			vertexconsumer1.putBakedQuad(pose, quad, breakQuadInstance);
		    }
		}
		for (BakedQuad quad : part.getQuads(null)) {
		    breakQuadInstance.setColor(-1);
		    vertexconsumer1.putBakedQuad(pose, quad, breakQuadInstance);
		}
	    }
	} finally {
	    breakParts.clear();
	}
	matrixStackIn.popPose();
    }
}
