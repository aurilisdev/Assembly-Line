package assemblyline.client.render.tile;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;

import assemblyline.client.render.ALWorldText;
import assemblyline.common.tile.TileCrate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.client.render.GeometryBufferSource;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentInventory;
import voltaic.prefab.utilities.math.MathUtils;

public class RenderCrate extends AbstractTileRenderer<TileCrate> {
    public RenderCrate(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileCrate tileCrate, float partialTicks, PoseStack matrixStackIn, GeometryBufferSource bufferIn,
	    int combinedLightIn, int combinedOverlayIn, Vec3 cameraPos) {
	if (tileCrate.getCount() <= 0)
	    return;

	for (Direction dir : Direction.values()) {
	    if (dir == Direction.UP || dir == Direction.DOWN)
		continue;

	    matrixStackIn.pushPose();
	    matrixStackIn.translate(0.5 + dir.getStepX() / 1.999, 0.3 + dir.getStepY() / 2.0,
		    0.5 + dir.getStepZ() / 1.999);
	    switch (dir) {
	    case EAST:
		matrixStackIn.mulPose(new Matrix4f().set(MathUtils.rotQuaternionDeg(0, -90, 0)));
		// matrixStackIn.mulPose(new Quaternion(0, -90, 0, true));
		break;
	    case NORTH:
		break;
	    case SOUTH:
		matrixStackIn.mulPose(new Matrix4f().set(MathUtils.rotQuaternionDeg(0, 180, 0)));
		// matrixStackIn.mulPose(new Quaternion(0, 180, 0, true));
		break;
	    case WEST:
		matrixStackIn.mulPose(new Matrix4f().set(MathUtils.rotQuaternionDeg(0, 90, 0)));
		// matrixStackIn.mulPose(new Quaternion(0, 90, 0, true));
		break;
	    default:
		break;
	    }

	    ItemStack item = ItemStack.EMPTY;
	    ComponentInventory inv = tileCrate.<ComponentInventory>requireComponent(IComponentType.Inventory);
	    for (ItemStack stack : inv.getItems()) {
		if (!stack.isEmpty()) {
		    item = stack;
		    break;
		}
	    }

	    Component displayNameIn = Component.literal(tileCrate.getCount() + "x" + item.getHoverName().getString());
	    Font fontrenderer = Minecraft.getInstance().font;
	    float scale = 0.025f / (fontrenderer.width(displayNameIn) / 32f);

	    matrixStackIn.scale(-scale, -scale, scale);
	    Matrix4f matrix4f = matrixStackIn.last().pose();
	    float f2 = -fontrenderer.width(displayNameIn) / 2.0f;
	    // 1.21.8: the colour argument is ARGB and an alpha of 0 renders nothing, so the
	    // label must be fully opaque to be visible. MC 26.2: Font#drawInBatch is gone;
	    // world-space
	    // text goes through ALWorldText onto the recorded buffer source (NS/Electro
	    // pattern).
	    ALWorldText.drawInBatch(fontrenderer, displayNameIn, f2, 0, 0xFFFFFFFF, matrix4f, bufferIn,
		    combinedLightIn);
	    matrixStackIn.popPose();

	    ItemStack stack = inv.getItem(0);
	    matrixStackIn.pushPose();
	    matrixStackIn.mulPose(new Matrix4f().set(MathUtils.rotVectorQuaternionDeg(-180, MathUtils.YP)));
	    // matrixStackIn.mulPose(Vector3f.YP.rotationDegrees(-180));

	    if (dir == Direction.NORTH)
		matrixStackIn.translate(-1, 0, 0);
	    if (dir == Direction.EAST) {
		matrixStackIn.translate(-1, 0, -1);
		matrixStackIn.mulPose(new Matrix4f().set(MathUtils.rotVectorQuaternionDeg(-90, MathUtils.YP)));
		// matrixStackIn.mulPose(Vector3f.YP.rotationDegrees(-90));
	    }
	    if (dir == Direction.SOUTH) {
		matrixStackIn.translate(0, 0, -1);
		matrixStackIn.mulPose(new Matrix4f().set(MathUtils.rotVectorQuaternionDeg(-180, MathUtils.YP)));
		// matrixStackIn.mulPose(Vector3f.YP.rotationDegrees(-180));
	    }
	    if (dir == Direction.WEST)
		matrixStackIn.mulPose(new Matrix4f().set(MathUtils.rotVectorQuaternionDeg(90, MathUtils.YP)));
	    // matrixStackIn.mulPose(Vector3f.YP.rotationDegrees(90));

	    matrixStackIn.translate(0.5, 0.6, 0);
	    if (stack.getItem() instanceof BlockItem) {
		matrixStackIn.scale(0.35f, 0.35f, 0.35f);
	    } else {
		matrixStackIn.scale(0.4f, 0.4f, 0.4f);
	    }

	    // MC 1.21.11 removed ItemRenderer#renderStatic; the base class records and
	    // submits an equivalent item render state.
	    renderItem(stack, ItemDisplayContext.NONE, 0xF000F0, combinedOverlayIn, matrixStackIn, bufferIn,
		    tileCrate.getLevel(), 0);
	    matrixStackIn.popPose();
	}
    }
}
