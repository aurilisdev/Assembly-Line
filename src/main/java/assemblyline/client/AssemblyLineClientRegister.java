package assemblyline.client;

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
import net.minecraft.client.renderer.block.model.SimpleModelWrapper;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent.RegisterStandalone;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelBaker;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import voltaic.client.guidebook.ScreenGuidebook;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = AssemblyLine.ID, value = { Dist.CLIENT })
public class AssemblyLineClientRegister {

    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_CONVEYOR = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/conveyorbelt"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_CONVEYORCLEAR = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/conveyorbeltclear"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_CONVEYORRIGHTCLEAR = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/conveyorbeltrightclear"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_CONVEYORLEFTCLEAR = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/conveyorbeltleftclear"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_CONVEYORANIMATED = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/conveyorbeltrunning"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_CONVEYORANIMATEDCLEAR = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/conveyorbeltrunningclear"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_CONVEYORANIMATEDRIGHTCLEAR = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/conveyorbeltrunningrightclear"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_CONVEYORANIMATEDLEFTCLEAR = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/conveyorbeltrunningleftclear"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_SLOPEDCONVEYOR = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/conveyorbeltsloped"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_SLOPEDCONVEYORANIMATED = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/conveyorbeltslopedrunning"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_SLOPEDCONVEYORUP = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/conveyorbeltslopedup"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_SLOPEDCONVEYORUPANIMATED = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/conveyorbeltslopeduprunning"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_SLOPEDCONVEYORDOWN = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/conveyorbeltslopeddown"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_SLOPEDCONVEYORDOWNANIMATED = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/conveyorbeltslopeddownrunning"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_MANIPULATORINPUT = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/manipulatorinput"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_MANIPULATORINPUTRUNNING = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/manipulatorinputrunning"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_MANIPULATOROUTPUT = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/manipulatoroutput"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_MANIPULATOROUTPUTRUNNING = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/manipulatoroutputrunning"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_ELEVATOR = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/elevatorbelt"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_ELEVATORRUNNING = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/elevatorbeltrunning"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_ELEVATORBUTLAST = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/elevatorbeltbutlast"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_ELEVATORRUNNINGBUTLAST = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/elevatorbeltrunningbutlast"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_ELEVATORBOTTOM = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/elevatorbeltbottom"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_ELEVATORBOTTOMRUNNING = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/elevatorbeltbottomrunning"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_ELEVATORBOTTOMBUTLAST = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/elevatorbeltbottombutlast"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_ELEVATORBOTTOMRUNNINGBUTLAST = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/elevatorbeltbottomrunningbutlast"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_MANIPULATOR = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/manipulator"));

    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_SORTERBELT = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/sorterbelt"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_SORTERBELT_RUNNING = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/sorterbeltrunning"));

    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_BLOCKBREAKERWHEEL = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/blockbreakerwheel"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_MOBGRINDERSIDEWHEEL = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/mobgrindersidewheel"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_MOBGRINDERCENTERWHEEL = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/mobgrindercenterwheel"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_RANCHERLEFT = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/rancherleft"));
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_RANCHERRIGHT = new StandaloneModelKey<>(
	    AssemblyLine.rl("block/rancherright"));

    /**
     * 1.21.5 bakes standalone models from identity-compared
     * {@link StandaloneModelKey} instances registered by a
     * {@link StandaloneModelBaker} in {@link RegisterStandalone} — the old
     * {@code ModelEvent.RegisterAdditional} / resource-location-keyed form is gone
     * (same pattern as Modular Force Fields). Lookups must therefore go through the
     * very same key instance the renderer registered, which is why every
     * {@code MODEL_*} constant above is now a key.
     */
    public static SimpleModelWrapper standaloneModel(StandaloneModelKey<SimpleModelWrapper> model) {
	return Minecraft.getInstance().getModelManager().getStandaloneModel(model);
    }

    public static void setup() {
	AssemblyLineClientEvents.init();

	ScreenGuidebook.addGuidebookModule(new ModuleAssemblyLine());
    }

    @SubscribeEvent
    public static void registerMenus(RegisterMenuScreensEvent event) {
	event.register(AssemblyLineMenuTypes.CONTAINER_SORTERBELT.get(), ScreenSorterBelt::new);
	event.register(AssemblyLineMenuTypes.CONTAINER_AUTOCRAFTER.get(), ScreenAutocrafter::new);
	event.register(AssemblyLineMenuTypes.CONTAINER_BLOCKPLACER.get(), ScreenBlockPlacer::new);
	event.register(AssemblyLineMenuTypes.CONTAINER_BLOCKBREAKER.get(), ScreenBlockBreaker::new);
	event.register(AssemblyLineMenuTypes.CONTAINER_MOBGRINDER.get(), ScreenMobGrinder::new);
	event.register(AssemblyLineMenuTypes.CONTAINER_RANCHER.get(), ScreenRancher::new);
	event.register(AssemblyLineMenuTypes.CONTAINER_FARMER.get(), ScreenFarmer::new);
    }

    @SubscribeEvent
    public static void onModelEvent(RegisterStandalone event) {
	event.register(MODEL_CONVEYOR, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_CONVEYORCLEAR, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_CONVEYORRIGHTCLEAR, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_CONVEYORLEFTCLEAR, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_CONVEYORANIMATED, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_CONVEYORANIMATEDCLEAR, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_CONVEYORANIMATEDRIGHTCLEAR, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_CONVEYORANIMATEDLEFTCLEAR, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_SLOPEDCONVEYOR, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_SLOPEDCONVEYORANIMATED, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_SLOPEDCONVEYORUP, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_SLOPEDCONVEYORUPANIMATED, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_SLOPEDCONVEYORDOWN, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_SLOPEDCONVEYORDOWNANIMATED, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_MANIPULATORINPUT, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_MANIPULATORINPUTRUNNING, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_MANIPULATOROUTPUT, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_MANIPULATOROUTPUTRUNNING, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_ELEVATOR, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_ELEVATORRUNNING, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_ELEVATORBOTTOM, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_ELEVATORBOTTOMRUNNING, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_ELEVATORBUTLAST, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_ELEVATORRUNNINGBUTLAST, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_ELEVATORBOTTOMBUTLAST, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_ELEVATORBOTTOMRUNNINGBUTLAST, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_MANIPULATOR, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_SORTERBELT, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_SORTERBELT_RUNNING, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_BLOCKBREAKERWHEEL, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_MOBGRINDERCENTERWHEEL, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_MOBGRINDERSIDEWHEEL, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_RANCHERLEFT, StandaloneModelBaker.simpleModelWrapper());
	event.register(MODEL_RANCHERRIGHT, StandaloneModelBaker.simpleModelWrapper());
    }

    @SubscribeEvent
    public static void registerEntities(EntityRenderersEvent.RegisterRenderers event) {
	event.registerBlockEntityRenderer(AssemblyLineTiles.TILE_CRATE.get(), RenderCrate::new);
	event.registerBlockEntityRenderer(AssemblyLineTiles.TILE_BELT.get(), RenderConveyorBelt::new);
	event.registerBlockEntityRenderer(AssemblyLineTiles.TILE_BLOCKBREAKER.get(), RenderBlockBreaker::new);
	event.registerBlockEntityRenderer(AssemblyLineTiles.TILE_MOBGRINDER.get(), RenderMobGrinder::new);
	event.registerBlockEntityRenderer(AssemblyLineTiles.TILE_RANCHER.get(), RenderRancher::new);
	event.registerBlockEntityRenderer(AssemblyLineTiles.TILE_FARMER.get(), RenderFarmer::new);
	event.registerBlockEntityRenderer(AssemblyLineTiles.TILE_SORTERBELT.get(), RenderSorterBelt::new);
    }
}
