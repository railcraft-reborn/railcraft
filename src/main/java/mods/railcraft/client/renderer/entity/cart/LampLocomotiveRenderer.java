package mods.railcraft.client.renderer.entity.cart;

import com.mojang.blaze3d.vertex.PoseStack;
import mods.railcraft.api.core.RailcraftConstants;
import mods.railcraft.client.model.LocomotiveLampModel;
import mods.railcraft.client.util.RenderUtil;
import mods.railcraft.world.entity.vehicle.locomotive.Locomotive;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public abstract class LampLocomotiveRenderer extends DefaultLocomotiveRenderer {

  private final LocomotiveLampModel lampModel;
  private final ResourceLocation lampTextureOn;
  private final ResourceLocation lampTextureOff;

  protected LampLocomotiveRenderer(EntityRendererProvider.Context context, String modelTag,
      EntityModel<? super Locomotive> model, EntityModel<? super Locomotive> snowLayer,
      ModelLayerLocation lampLayer) {
    super(context, modelTag, model, snowLayer);

    this.lampModel = new LocomotiveLampModel(context.bakeLayer(lampLayer));

    this.lampTextureOn =
        RailcraftConstants.rl("textures/entity/locomotive/" + modelTag + "/lamp_on.png");
    this.lampTextureOff =
        RailcraftConstants.rl("textures/entity/locomotive/" + modelTag + "/lamp_off.png");
  }

  @Override
  public void renderBody(Locomotive cart, float time, PoseStack poseStack,
      MultiBufferSource renderTypeBuffer, int packedLight, int color) {
    super.renderBody(cart, time, poseStack, renderTypeBuffer, packedLight, color);
    poseStack.pushPose();
    poseStack.scale(-1, -1, 1);
    poseStack.translate(0.05F, 0, 0);

    boolean bright = cart.getMode() == Locomotive.Mode.RUNNING;

    var vertexBuilder = renderTypeBuffer
        .getBuffer(this.lampModel.renderType(bright ? this.lampTextureOn : this.lampTextureOff));

    this.lampModel.renderToBuffer(poseStack, vertexBuilder,
        bright ? RenderUtil.FULL_LIGHT : packedLight, OverlayTexture.NO_OVERLAY, color);
    poseStack.popPose();
  }
}
