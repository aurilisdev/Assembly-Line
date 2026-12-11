package assemblyline.client;

import java.util.ArrayList;
import java.util.List;

import assemblyline.client.event.levelstage.HandlerFarmerLines;
import assemblyline.client.event.levelstage.HandlerHarvesterLines;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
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
	LEVEL_STAGE_RENDER_HANDLERS.forEach(handler -> {
	    if (handler.shouldRender()) {
		// TODO(1.21.8-open-question): RenderLevelStageEvent.getProjectionMatrix() was
		// removed in 1.21.8; only
		// getModelViewMatrix() remains on the event. Both line handlers draw boxes
		// through the event PoseStack
		// and do not consume this matrix, so the substitution is expected to preserve
		// behaviour, but visual
		// parity is unverified (a fresh world has no farmer/harvester lines to exercise
		// it).
		handler.render(event.getCamera(), event.getFrustum(), event.getLevelRenderer(), event.getPoseStack(),
			event.getModelViewMatrix(), Minecraft.getInstance(), event.getRenderTick(),
			event.getPartialTick());
	    }
	});
    }

    @SubscribeEvent
    public static void wipeRenderHashes(ClientPlayerNetworkEvent.LoggingOut event) {
	Player player = event.getPlayer();
	if (player != null) {
	    LEVEL_STAGE_RENDER_HANDLERS.forEach(AbstractLevelStageHandler::clear);
	}
    }

}
