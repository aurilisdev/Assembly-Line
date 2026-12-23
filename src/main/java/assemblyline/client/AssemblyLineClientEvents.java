package assemblyline.client;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Quaternionf;

import com.mojang.blaze3d.vertex.PoseStack;

import assemblyline.client.event.levelstage.HandlerFarmerLines;
import assemblyline.client.event.levelstage.HandlerHarvesterLines;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import voltaic.client.event.AbstractLevelStageHandler;

@EventBusSubscriber(value = Dist.CLIENT)
public class AssemblyLineClientEvents {

    private static final List<AbstractLevelStageHandler> LEVEL_STAGE_RENDER_HANDLERS = new ArrayList<>();

    public static void init() {
	LEVEL_STAGE_RENDER_HANDLERS.add(HandlerHarvesterLines.INSTANCE);
	LEVEL_STAGE_RENDER_HANDLERS.add(HandlerFarmerLines.INSTANCE);
    }

    /*
     * 1.21.8: RenderLevelStageEvent became abstract, lost getStage() and the Stage
     * enum, and every render stage is now its own event subclass. Stage gating
     * therefore moved from shouldRender(Stage) into per-subclass subscription:
     * HandlerFarmerLines and HandlerHarvesterLines used to filter on
     * AFTER_TRIPWIRE_BLOCKS, so they are invoked from that subclass only. Same
     * pattern as Ballistix, Electrodynamics and Nuclear-Science client events. See
     * PORTING_NOTES_1.21.8.md.
     */
    // MC 26.1: the AFTER_TRIPWIRE_BLOCKS stage was dropped;
    // AfterTranslucentParticles is
    // the next stage after translucent blocks (same substitution as
    // Ballistix/Electrodynamics).
    @SubscribeEvent
    public static void handleRenderAfterTripwireBlocks(RenderLevelStageEvent.AfterTranslucentParticles event) {
	// MC 1.21.11 removed the camera, culling frustum, render tick and delta tracker
	// from RenderLevelStageEvent. The camera comes from the game renderer; the
	// culling
	// frustum is rebuilt with vanilla's view-rotation matrix and the render state's
	// actual
	// frame projection matrix (GameRenderer#getProjectionMatrix is gone in MC
	// 26.1), so
	// no options-FOV widening is required. The render tick passes world game time
	// and the
	// delta tracker the frame tracker; the line handlers read neither. See
	// PORTING_NOTES_1.21.11.md.
	PoseStack poseStack = event.getPoseStack();
	Minecraft minecraft = Minecraft.getInstance();
	// MC 26.2: GameRenderer#getMainCamera became mainCamera.
	Camera camera = minecraft.gameRenderer.mainCamera();
	Frustum frustum = new Frustum(new Matrix4f().rotation(camera.rotation().conjugate(new Quaternionf())),
		new Matrix4f(event.getLevelRenderState().cameraRenderState.projectionMatrix));
	Vec3 cameraPosition = camera.position();
	frustum.prepare(cameraPosition.x, cameraPosition.y, cameraPosition.z);
	for (AbstractLevelStageHandler handler : LEVEL_STAGE_RENDER_HANDLERS) {
	    if (handler.shouldRender()) {
		// MC 26.1: getModelViewMatrix() returns the immutable Matrix4fc; the handler
		// contract takes a mutable Matrix4f, so copy the snapshot.
		handler.render(camera, frustum, event.getLevelRenderer(), poseStack,
			new Matrix4f(event.getModelViewMatrix()), minecraft, (int) event.getLevelRenderState().gameTime,
			minecraft.getDeltaTracker());
	    }
	}
    }

    @SubscribeEvent
    public static void wipeRenderHashes(ClientPlayerNetworkEvent.LoggingOut event) {
	Player player = event.getPlayer();
	if (player != null) {
	    LEVEL_STAGE_RENDER_HANDLERS.forEach(AbstractLevelStageHandler::clear);
	}
    }

}
