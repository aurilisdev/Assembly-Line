package assemblyline.registers;

import assemblyline.AssemblyLine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import voltaic.prefab.utilities.BlockEntityUtils;

public class AssemblyLineAttachmentTypes {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister
	    .create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, AssemblyLine.ID);

    /*
     * 1.21.8: AttachmentType.Builder.serialize no longer accepts a bare Codec<T> -
     * only IAttachmentSerializer or MapCodec overloads remain. Wrap the codec in a
     * keyed serializer; read and write use the same "pos" key so the value
     * round-trips, and a missing field falls back to the out-of-reach default. Same
     * bridge shape Ballistix uses, minus the legacy CompoundTag reconstruction
     * (single scalar, no list layout).
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<BlockPos>> GRINDER_KILLED_MOB = ATTACHMENT_TYPES
	    .register("grinderkilledmob", () -> AttachmentType.builder(() -> BlockEntityUtils.OUT_OF_REACH)
		    .serialize(new IAttachmentSerializer<BlockPos>() {
			@Override
			public BlockPos read(IAttachmentHolder holder, ValueInput input) {
			    return input.read("pos", BlockPos.CODEC).orElse(BlockEntityUtils.OUT_OF_REACH);
			}

			@Override
			public boolean write(@SuppressWarnings("null") BlockPos attachment, ValueOutput output) {
			    output.store("pos", BlockPos.CODEC, attachment);
			    return true;
			}
		    }).build());
}
