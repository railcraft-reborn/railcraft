package mods.railcraft.client.renderer.entity.cart;

import mods.railcraft.client.model.ElectricLocomotiveModel;
import mods.railcraft.client.model.RailcraftModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class ElectricLocomotiveRenderer extends LampLocomotiveRenderer {

  public ElectricLocomotiveRenderer(EntityRendererProvider.Context context) {
    super(context, "electric",
        new ElectricLocomotiveModel(context.bakeLayer(RailcraftModelLayers.ELECTRIC_LOCOMOTIVE)),
        new ElectricLocomotiveModel(
            context.bakeLayer(RailcraftModelLayers.ELECTRIC_LOCOMOTIVE_SNOW)),
        RailcraftModelLayers.ELECTRIC_LOCOMOTIVE_LAMP);
  }
}
