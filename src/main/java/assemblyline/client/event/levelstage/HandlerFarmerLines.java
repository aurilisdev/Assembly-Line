package assemblyline.client.event.levelstage;

import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Pair;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.ARGB;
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

	if (farmerLines.isEmpty())
	    return;

	// MC 26.2: MultiBufferSource, ShapeRenderer and Minecraft#renderBuffers are
	// gone and the
	// level-stage handlers expose no submit collector, so the outlines go through
	// the per-frame
	// gizmo pipeline (same substitution Ballistix's HandlerDetectorLines makes).
	// Gizmos are
	// world-space, which drops the old camera translation; each edge keeps its
	// per-box colour
	// at the original 1 px line width.
	try (var _ = minecraft.levelRenderer.collectPerFrameRenderThreadGizmos()) {
	    for (Entry<BlockPos, Pair<Color[], List<AABB>>> en : farmerLines.entrySet()) {
		Color[] rgbaValues = en.getValue().getFirst();
		List<AABB> lines = en.getValue().getSecond();
		for (int i = 0; i < lines.size(); i++) {
		    AABB box = lines.get(i).deflate(0.01);
		    float[] rgba = rgbaValues[i].colorFloatArr();
		    int argb = ARGB.colorFromFloat(rgba[3], rgba[0], rgba[1], rgba[2]);
		    Vec3 min = new Vec3(box.minX, box.minY, box.minZ);
		    Vec3 max = new Vec3(box.maxX, box.maxY, box.maxZ);
		    // Edges along X (y and z corners held fixed).
		    outlineEdge(min, max, 0, 0, 0, 1, 0, 0, argb);
		    outlineEdge(min, max, 0, 0, 1, 1, 0, 1, argb);
		    outlineEdge(min, max, 0, 1, 0, 1, 1, 0, argb);
		    outlineEdge(min, max, 0, 1, 1, 1, 1, 1, argb);
		    // Edges along Y (x and z corners held fixed).
		    outlineEdge(min, max, 0, 0, 0, 0, 1, 0, argb);
		    outlineEdge(min, max, 1, 0, 0, 1, 1, 0, argb);
		    outlineEdge(min, max, 0, 0, 1, 0, 1, 1, argb);
		    outlineEdge(min, max, 1, 0, 1, 1, 1, 1, argb);
		    // Edges along Z (x and y corners held fixed).
		    outlineEdge(min, max, 0, 0, 0, 0, 0, 1, argb);
		    outlineEdge(min, max, 1, 0, 0, 1, 0, 1, argb);
		    outlineEdge(min, max, 0, 1, 0, 0, 1, 1, argb);
		    outlineEdge(min, max, 1, 1, 0, 1, 1, 1, argb);
		}
	    }
	}

    }

    /**
     * Draws one AABB edge; the axis flags pick which min/max corner each endpoint
     * uses.
     */
    private static void outlineEdge(Vec3 min, Vec3 max, int ax0, int ay0, int az0, int ax1, int ay1, int az1,
	    int argb) {
	Gizmos.line(corner(min, max, ax0, ay0, az0), corner(min, max, ax1, ay1, az1), argb, 1.0F);
    }

    private static Vec3 corner(Vec3 min, Vec3 max, int ax, int ay, int az) {
	return new Vec3(ax == 0 ? min.x : max.x, ay == 0 ? min.y : max.y, az == 0 ? min.z : max.z);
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
