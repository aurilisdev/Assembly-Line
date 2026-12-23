package assemblyline.client.event.levelstage;

import java.util.HashMap;
import java.util.Map.Entry;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import voltaic.client.event.AbstractLevelStageHandler;

public class HandlerHarvesterLines extends AbstractLevelStageHandler {

    public static final HandlerHarvesterLines INSTANCE = new HandlerHarvesterLines();

    private final HashMap<BlockPos, AABB> outlines = new HashMap<>();

    @Override
    public void render(Camera camera, Frustum frustum, LevelRenderer levelRenderer, PoseStack stack, Matrix4f matrix4f,
	    Minecraft minecraft, int renderTick, DeltaTracker deltaTracker) {

	if (outlines.isEmpty())
	    return;

	// MC 26.2: MultiBufferSource, ShapeRenderer and Minecraft#renderBuffers are
	// gone and the
	// level-stage handlers expose no submit collector, so the outlines go through
	// the per-frame
	// gizmo pipeline (same substitution Ballistix's HandlerDetectorLines makes).
	// Gizmos are
	// world-space, which drops the old camera translation; the white outline is
	// drawn edge by
	// edge at the original 1 px line width.
	try (var _ = minecraft.levelRenderer.collectPerFrameRenderThreadGizmos()) {
	    for (Entry<BlockPos, AABB> en : outlines.entrySet()) {
		AABB box = en.getValue().deflate(0.001);
		Vec3 min = new Vec3(box.minX, box.minY, box.minZ);
		Vec3 max = new Vec3(box.maxX, box.maxY, box.maxZ);
		// Edges along X (y and z corners held fixed).
		outlineEdge(min, max, 0, 0, 0, 1, 0, 0);
		outlineEdge(min, max, 0, 0, 1, 1, 0, 1);
		outlineEdge(min, max, 0, 1, 0, 1, 1, 0);
		outlineEdge(min, max, 0, 1, 1, 1, 1, 1);
		// Edges along Y (x and z corners held fixed).
		outlineEdge(min, max, 0, 0, 0, 0, 1, 0);
		outlineEdge(min, max, 1, 0, 0, 1, 1, 0);
		outlineEdge(min, max, 0, 0, 1, 0, 1, 1);
		outlineEdge(min, max, 1, 0, 1, 1, 1, 1);
		// Edges along Z (x and y corners held fixed).
		outlineEdge(min, max, 0, 0, 0, 0, 0, 1);
		outlineEdge(min, max, 1, 0, 0, 1, 0, 1);
		outlineEdge(min, max, 0, 1, 0, 0, 1, 1);
		outlineEdge(min, max, 1, 1, 0, 1, 1, 1);
	    }
	}

    }

    /**
     * Draws one AABB edge; the axis flags pick which min/max corner each endpoint
     * uses.
     */
    private static void outlineEdge(Vec3 min, Vec3 max, int ax0, int ay0, int az0, int ax1, int ay1, int az1) {
	Gizmos.line(corner(min, max, ax0, ay0, az0), corner(min, max, ax1, ay1, az1), 0xFFFFFFFF, 1.0F);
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
	outlines.clear();
    }

    public static boolean containsLines(BlockPos pos) {
	return INSTANCE.outlines.containsKey(pos);
    }

    public static void addLines(BlockPos pos, AABB lines) {
	INSTANCE.outlines.put(pos, lines);
    }

    public static void removeLines(BlockPos pos) {
	INSTANCE.outlines.remove(pos);
    }

}
