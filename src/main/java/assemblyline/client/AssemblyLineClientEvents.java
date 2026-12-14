package assemblyline.client;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Quaternionf;

import assemblyline.client.event.levelstage.HandlerFarmerLines;
import assemblyline.client.event.levelstage.HandlerHarvesterLines;
import com.mojang.blaze3d.vertex.PoseStack;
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
    @SubscribeEvent
    public static void handleRenderAfterTripwireBlocks(RenderLevelStageEvent.AfterTripwireBlocks event) {
	// MC 1.21.11 removed the camera, culling frustum, render tick and delta tracker
	// from RenderLevelStageEvent, and the event pose stack may be null for some
	// stages. Same substitution as Electrodynamics' renderLevelStage helper: the
	// camera comes from the game renderer; the culling frustum is rebuilt with the
	// same view-rotation and projection matrices vanilla uses in GameRenderer#renderLevel,
	// widened to the options FOV * 1.5 so it can never be narrower than the render
	// frustum and cull on-screen geometry. The render tick passes the world game time
	// and the delta tracker the frame tracker; the line handlers read neither. See
	// PORTING_NOTES_1.21.11.md.
	PoseStack poseStack = event.getPoseStack();
	if (poseStack == null)
		return;
	Minecraft minecraft = Minecraft.getInstance();
	Camera camera = minecraft.gameRenderer.getMainCamera();
	Frustum frustum = new Frustum(new Matrix4f().rotation(camera.rotation().conjugate(new Quaternionf())),
		minecraft.gameRenderer
			.getProjectionMatrix(Math.max(minecraft.options.fov().get().floatValue() * 1.5F, 90.0F)));
	Vec3 cameraPosition = camera.position();
	frustum.prepare(cameraPosition.x, cameraPosition.y, cameraPosition.z);
	for (AbstractLevelStageHandler handler : LEVEL_STAGE_RENDER_HANDLERS) {
	    if (handler.shouldRender()) {
		handler.render(camera, frustum, event.getLevelRenderer(), poseStack,
			event.getModelViewMatrix(), minecraft, (int) event.getLevelRenderState().gameTime,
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
