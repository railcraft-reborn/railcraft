package mods.railcraft.client.renderer.entity.cart;

import mods.railcraft.client.model.DieselLocomotiveModel;
import mods.railcraft.client.model.RailcraftModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class DieselLocomotiveRenderer extends LampLocomotiveRenderer {

  public DieselLocomotiveRenderer(EntityRendererProvider.Context context) {
    super(context, "diesel",
        new DieselLocomotiveModel(context.bakeLayer(RailcraftModelLayers.DIESEL_LOCOMOTIVE)),
        new DieselLocomotiveModel(context.bakeLayer(RailcraftModelLayers.DIESEL_LOCOMOTIVE_SNOW)),
        RailcraftModelLayers.DIESEL_LOCOMOTIVE_LAMP);
  }
}
