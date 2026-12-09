package assemblyline.datagen.client;

import assemblyline.AssemblyLine;
import assemblyline.registers.AssemblyLineSounds;
import net.minecraft.data.PackOutput;
import voltaic.datagen.utils.client.BaseSoundProvider;

public class AssemblyLineSoundProvider extends BaseSoundProvider {

    // 1.21.4: the ExistingFileHelper constructor parameter is gone along with the
    // helper.
    public AssemblyLineSoundProvider(PackOutput output) {
	super(output, AssemblyLine.ID);
    }

    @Override
    public void registerSounds() {
	add(AssemblyLineSounds.SOUND_BLOCKBREAKER);
    }
}
