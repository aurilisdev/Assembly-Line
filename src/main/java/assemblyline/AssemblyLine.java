package assemblyline;

import assemblyline.client.AssemblyLineClientRegister;
import assemblyline.common.block.AssemblyLineVoxelShapes;
import assemblyline.common.settings.AssemblyLineConfig;
import assemblyline.registers.UnifiedAssemblyLineRegister;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(AssemblyLine.ID)
@EventBusSubscriber(modid = AssemblyLine.ID)
public final class AssemblyLine {

    public static final String ID = "assemblyline";
    public static final String NAME = "Assembly Line";

    public AssemblyLine(IEventBus bus, ModContainer container) {
	container.registerConfig(ModConfig.Type.COMMON, AssemblyLineConfig.getInstance().SPEC);
	// MC 1.21.9 turned the FMLEnvironment.dist field into a getter.
	if (FMLEnvironment.getDist() == Dist.CLIENT) {
	    container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
	}
	AssemblyLineVoxelShapes.init();
	UnifiedAssemblyLineRegister.register(bus);
    }

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {

    }

    @SubscribeEvent
    @OnlyIn(Dist.CLIENT)
    public static void onClientSetup(FMLClientSetupEvent event) {
	event.enqueueWork(() -> { AssemblyLineClientRegister.setup(); });
    }

    public static final Identifier rl(String path) {
	return Identifier.fromNamespaceAndPath(AssemblyLine.ID, path);
    }

}
