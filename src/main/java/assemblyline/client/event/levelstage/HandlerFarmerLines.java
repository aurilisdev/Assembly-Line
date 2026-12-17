package assemblyline.client.event.levelstage;

import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.datafixers.util.Pair;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import voltaic.client.event.AbstractLevelStageHandler;
import voltaic.prefab.utilities.math.Color;

public class HandlerFarmerLines extends AbstractLevelStageHandler {

    public static final HandlerFarmerLines INSTANCE = new HandlerFarmerLines();

    private final HashMap<BlockPos, Pair<Color[], List<AABB>>> farmerLines = new HashMap<>();

    @Override
    public void render(Camera camera, Frustum frustum, LevelRenderer levelRenderer, PoseStack stack, Matrix4f matrix4f,
	    Minecraft minecraft, int renderTick, DeltaTracker deltaTracker) {

	stack.pushPose();

	MultiBufferSource.BufferSource buffer = minecraft.renderBuffers().bufferSource();
	VertexConsumer builder = buffer.getBuffer(RenderTypes.LINES);
	Vec3 camPos = camera.position();

	stack.translate(-camPos.x, -camPos.y, -camPos.z);

	for (Entry<BlockPos, Pair<Color[], List<AABB>>> en : farmerLines.entrySet()) {
	    Color[] rgbaValues = en.getValue().getFirst();
	    List<AABB> lines = en.getValue().getSecond();
	    for (int i = 0; i < lines.size(); i++) {
		AABB box = lines.get(i).deflate(0.01);
		float[] rgba = rgbaValues[i].colorFloatArr();

		// MC 1.21.9 removed ShapeRenderer.renderLineBox; Block.box reproduces the same
		// edges and ARGB.colorFromFloat carries the per-box colour (width 1.0F matches
		// the old default line width).
		ShapeRenderer.renderShape(stack, builder,
			Block.box(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ), 0.0, 0.0, 0.0,
			ARGB.colorFromFloat(rgba[3], rgba[0], rgba[1], rgba[2]), 1.0F);

	    }
	}

	stack.popPose();

    }

    /*
     * 1.21.8: RenderLevelStageEvent.Stage was removed, so the enum gate has nowhere
     * to live. This handler used to filter on AFTER_TRIPWIRE_BLOCKS and is now
     * invoked only from that stage's event subclass in
     * AssemblyLineClientEvents.handleRenderAfterTripwireBlocks, so no per-handler
     * state is needed here.
     */
    @Override
    public boolean shouldRender() {
	return true;
    }

    @Override
    public void clear() {
	farmerLines.clear();
    }

    public static boolean isBeingRendered(BlockPos pos) {
	return INSTANCE.farmerLines.containsKey(pos);
    }

    public static void remove(BlockPos pos) {
	INSTANCE.farmerLines.remove(pos);
    }

    public static void addRenderData(BlockPos pos, Pair<Color[], List<AABB>> data) {
	INSTANCE.farmerLines.put(pos, data);
    }

}
