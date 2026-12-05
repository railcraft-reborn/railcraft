package mods.railcraft.client.gui.screen.inventory;

import mods.railcraft.api.core.RailcraftConstants;
import mods.railcraft.client.gui.screen.inventory.widget.FluidGaugeRenderer;
import mods.railcraft.client.gui.screen.inventory.widget.GaugeRenderer;
import mods.railcraft.gui.widget.FluidGaugeWidget;
import mods.railcraft.gui.widget.GaugeWidget;
import mods.railcraft.world.inventory.DieselLocomotiveMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class DieselLocomotiveScreen extends LocomotiveScreen<DieselLocomotiveMenu> {

  private static final ResourceLocation TEXTURE_LOCATION =
      RailcraftConstants.rl("textures/gui/container/diesel_locomotive.png");

  public DieselLocomotiveScreen(DieselLocomotiveMenu menu, Inventory inv, Component title) {
    super(menu, inv, title, "diesel");
    this.imageHeight = DieselLocomotiveMenu.HEIGHT;
    this.inventoryLabelY = 110;
    for (var widget : this.menu.getWidgets()) {
      if (widget instanceof FluidGaugeWidget fluidGaugeWidget) {
        this.registerWidgetRenderer(new FluidGaugeRenderer(fluidGaugeWidget));
      } else if (widget instanceof GaugeWidget gaugeWidget) {
        this.registerWidgetRenderer(new GaugeRenderer(gaugeWidget));
      }
    }
  }

  @Override
  public ResourceLocation getWidgetsTexture() {
    return TEXTURE_LOCATION;
  }
}
