package assemblyline.client;

import org.jspecify.annotations.Nullable;

import assemblyline.AssemblyLine;
import assemblyline.client.guidebook.ModuleAssemblyLine;
import assemblyline.client.render.tile.RenderBlockBreaker;
import assemblyline.client.render.tile.RenderConveyorBelt;
import assemblyline.client.render.tile.RenderCrate;
import assemblyline.client.render.tile.RenderFarmer;
import assemblyline.client.render.tile.RenderMobGrinder;
import assemblyline.client.render.tile.RenderRancher;
import assemblyline.client.render.tile.RenderSorterBelt;
import assemblyline.client.screen.ScreenAutocrafter;
import assemblyline.client.screen.ScreenBlockBreaker;
import assemblyline.client.screen.ScreenBlockPlacer;
import assemblyline.client.screen.ScreenFarmer;
import assemblyline.client.screen.ScreenMobGrinder;
import assemblyline.client.screen.ScreenRancher;
import assemblyline.client.screen.ScreenSorterBelt;
import assemblyline.registers.AssemblyLineMenuTypes;
import assemblyline.registers.AssemblyLineTiles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ModelEvent.RegisterStandalone;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import voltaic.client.guidebook.ScreenGuidebook;

@EventBusSubscriber(modid = AssemblyLine.ID, value = { Dist.CLIENT })
public class AssemblyLineClientRegister {

    public static final StandaloneModelKey<BlockStateModelPart> MODEL_CONVEYOR = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/conveyorbelt").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_CONVEYORCLEAR = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/conveyorbeltclear").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_CONVEYORRIGHTCLEAR = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/conveyorbeltrightclear").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_CONVEYORLEFTCLEAR = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/conveyorbeltleftclear").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_CONVEYORANIMATED = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/conveyorbeltrunning").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_CONVEYORANIMATEDCLEAR = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/conveyorbeltrunningclear").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_CONVEYORANIMATEDRIGHTCLEAR = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/conveyorbeltrunningrightclear").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_CONVEYORANIMATEDLEFTCLEAR = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/conveyorbeltrunningleftclear").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_SLOPEDCONVEYOR = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/conveyorbeltsloped").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_SLOPEDCONVEYORANIMATED = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/conveyorbeltslopedrunning").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_SLOPEDCONVEYORUP = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/conveyorbeltslopedup").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_SLOPEDCONVEYORUPANIMATED = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/conveyorbeltslopeduprunning").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_SLOPEDCONVEYORDOWN = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/conveyorbeltslopeddown").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_SLOPEDCONVEYORDOWNANIMATED = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/conveyorbeltslopeddownrunning").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_MANIPULATORINPUT = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/manipulatorinput").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_MANIPULATORINPUTRUNNING = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/manipulatorinputrunning").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_MANIPULATOROUTPUT = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/manipulatoroutput").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_MANIPULATOROUTPUTRUNNING = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/manipulatoroutputrunning").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_ELEVATOR = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/elevatorbelt").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_ELEVATORRUNNING = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/elevatorbeltrunning").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_ELEVATORBUTLAST = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/elevatorbeltbutlast").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_ELEVATORRUNNINGBUTLAST = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/elevatorbeltrunningbutlast").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_ELEVATORBOTTOM = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/elevatorbeltbottom").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_ELEVATORBOTTOMRUNNING = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/elevatorbeltbottomrunning").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_ELEVATORBOTTOMBUTLAST = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/elevatorbeltbottombutlast").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_ELEVATORBOTTOMRUNNINGBUTLAST = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/elevatorbeltbottomrunningbutlast").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_MANIPULATOR = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/manipulator").toString());

    public static final StandaloneModelKey<BlockStateModelPart> MODEL_SORTERBELT = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/sorterbelt").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_SORTERBELT_RUNNING = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/sorterbeltrunning").toString());

    public static final StandaloneModelKey<BlockStateModelPart> MODEL_BLOCKBREAKERWHEEL = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/blockbreakerwheel").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_MOBGRINDERSIDEWHEEL = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/mobgrindersidewheel").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_MOBGRINDERCENTERWHEEL = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/mobgrindercenterwheel").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_RANCHERLEFT = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/rancherleft").toString());
    public static final StandaloneModelKey<BlockStateModelPart> MODEL_RANCHERRIGHT = new StandaloneModelKey<>(
	    () -> AssemblyLine.rl("block/rancherright").toString());

    /**
     * 1.21.8 bakes standalone models from identity-compared
     * {@link StandaloneModelKey} instances registered by a
     * {@link SimpleUnbakedStandaloneModel} in {@link RegisterStandalone} — the old
     * {@code ModelEvent.RegisterAdditional} / resource-location-keyed form is gone
     * (same pattern as Modular Force Fields). Lookups must therefore go through the
     * very same key instance the renderer registered, which is why every
     * {@code MODEL_*} constant above is now a key.
     */
    public static @Nullable BlockStateModelPart standaloneModel(StandaloneModelKey<BlockStateModelPart> model) {
	return Minecraft.getInstance().getModelManager().getStandaloneModel(model);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
	event.enqueueWork(AssemblyLineClientRegister::setup);
    }

    public static void setup() {
	AssemblyLineClientEvents.init();

	ScreenGuidebook.addGuidebookModule(new ModuleAssemblyLine());
    }

    // MC 26.4: registration events for menu screens, particle providers and
    // entity/BER renderers were removed;
    // these deferred registers replace them and are bound to the mod bus from the
    // AssemblyLine constructor.
    private static final DependentDeferredRegister.MenuScreen MENUS = DependentDeferredRegister
	    .createMenuScreens(AssemblyLine.ID);
    private static final DependentDeferredRegister.EntityRenderers ENTITY_RENDERERS = DependentDeferredRegister
	    .createEntityRenderers(AssemblyLine.ID);
    private static final DependentDeferredRegister.BlockEntityRenderers BLOCK_ENTITY_RENDERERS = DependentDeferredRegister
	    .createBlockEntityRenderers(AssemblyLine.ID);

    public static void registerClientRegistries(IEventBus bus) {
	MENUS.register(bus);
	ENTITY_RENDERERS.register(bus);
	BLOCK_ENTITY_RENDERERS.register(bus);

	registerScreens();
	registerEntityRenderers();
	registerBlockEntityRenderers();
    }

    private static void registerScreens() {
	MENUS.registerScreen(AssemblyLineMenuTypes.CONTAINER_SORTERBELT, ScreenSorterBelt::new);
	MENUS.registerScreen(AssemblyLineMenuTypes.CONTAINER_AUTOCRAFTER, ScreenAutocrafter::new);
	MENUS.registerScreen(AssemblyLineMenuTypes.CONTAINER_BLOCKPLACER, ScreenBlockPlacer::new);
	MENUS.registerScreen(AssemblyLineMenuTypes.CONTAINER_BLOCKBREAKER, ScreenBlockBreaker::new);
	MENUS.registerScreen(AssemblyLineMenuTypes.CONTAINER_MOBGRINDER, ScreenMobGrinder::new);
	MENUS.registerScreen(AssemblyLineMenuTypes.CONTAINER_RANCHER, ScreenRancher::new);
	MENUS.registerScreen(AssemblyLineMenuTypes.CONTAINER_FARMER, ScreenFarmer::new);
    }

    // Assembly Line has no custom entity renderers, only block-entity renderers.
    private static void registerEntityRenderers() {
    }

    @SubscribeEvent
    public static void onModelEvent(RegisterStandalone event) {
	event.register(MODEL_CONVEYOR,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/conveyorbelt")));
	event.register(MODEL_CONVEYORCLEAR,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/conveyorbeltclear")));
	event.register(MODEL_CONVEYORRIGHTCLEAR,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/conveyorbeltrightclear")));
	event.register(MODEL_CONVEYORLEFTCLEAR,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/conveyorbeltleftclear")));
	event.register(MODEL_CONVEYORANIMATED,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/conveyorbeltrunning")));
	event.register(MODEL_CONVEYORANIMATEDCLEAR,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/conveyorbeltrunningclear")));
	event.register(MODEL_CONVEYORANIMATEDRIGHTCLEAR, SimpleUnbakedStandaloneModel
		.simpleModelWrapper(AssemblyLine.rl("block/conveyorbeltrunningrightclear")));
	event.register(MODEL_CONVEYORANIMATEDLEFTCLEAR,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/conveyorbeltrunningleftclear")));
	event.register(MODEL_SLOPEDCONVEYOR,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/conveyorbeltsloped")));
	event.register(MODEL_SLOPEDCONVEYORANIMATED,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/conveyorbeltslopedrunning")));
	event.register(MODEL_SLOPEDCONVEYORUP,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/conveyorbeltslopedup")));
	event.register(MODEL_SLOPEDCONVEYORUPANIMATED,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/conveyorbeltslopeduprunning")));
	event.register(MODEL_SLOPEDCONVEYORDOWN,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/conveyorbeltslopeddown")));
	event.register(MODEL_SLOPEDCONVEYORDOWNANIMATED, SimpleUnbakedStandaloneModel
		.simpleModelWrapper(AssemblyLine.rl("block/conveyorbeltslopeddownrunning")));
	event.register(MODEL_MANIPULATORINPUT,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/manipulatorinput")));
	event.register(MODEL_MANIPULATORINPUTRUNNING,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/manipulatorinputrunning")));
	event.register(MODEL_MANIPULATOROUTPUT,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/manipulatoroutput")));
	event.register(MODEL_MANIPULATOROUTPUTRUNNING,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/manipulatoroutputrunning")));
	event.register(MODEL_ELEVATOR,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/elevatorbelt")));
	event.register(MODEL_ELEVATORRUNNING,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/elevatorbeltrunning")));
	event.register(MODEL_ELEVATORBOTTOM,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/elevatorbeltbottom")));
	event.register(MODEL_ELEVATORBOTTOMRUNNING,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/elevatorbeltbottomrunning")));
	event.register(MODEL_ELEVATORBUTLAST,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/elevatorbeltbutlast")));
	event.register(MODEL_ELEVATORRUNNINGBUTLAST,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/elevatorbeltrunningbutlast")));
	event.register(MODEL_ELEVATORBOTTOMBUTLAST,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/elevatorbeltbottombutlast")));
	event.register(MODEL_ELEVATORBOTTOMRUNNINGBUTLAST, SimpleUnbakedStandaloneModel
		.simpleModelWrapper(AssemblyLine.rl("block/elevatorbeltbottomrunningbutlast")));
	event.register(MODEL_MANIPULATOR,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/manipulator")));
	event.register(MODEL_SORTERBELT,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/sorterbelt")));
	event.register(MODEL_SORTERBELT_RUNNING,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/sorterbeltrunning")));
	event.register(MODEL_BLOCKBREAKERWHEEL,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/blockbreakerwheel")));
	event.register(MODEL_MOBGRINDERCENTERWHEEL,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/mobgrindercenterwheel")));
	event.register(MODEL_MOBGRINDERSIDEWHEEL,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/mobgrindersidewheel")));
	event.register(MODEL_RANCHERLEFT,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/rancherleft")));
	event.register(MODEL_RANCHERRIGHT,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(AssemblyLine.rl("block/rancherright")));
    }

    private static void registerBlockEntityRenderers() {
	BLOCK_ENTITY_RENDERERS.registerRenderer(AssemblyLineTiles.TILE_CRATE, RenderCrate::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(AssemblyLineTiles.TILE_BELT, RenderConveyorBelt::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(AssemblyLineTiles.TILE_BLOCKBREAKER, RenderBlockBreaker::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(AssemblyLineTiles.TILE_MOBGRINDER, RenderMobGrinder::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(AssemblyLineTiles.TILE_RANCHER, RenderRancher::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(AssemblyLineTiles.TILE_FARMER, RenderFarmer::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(AssemblyLineTiles.TILE_SORTERBELT, RenderSorterBelt::new);
    }
}
